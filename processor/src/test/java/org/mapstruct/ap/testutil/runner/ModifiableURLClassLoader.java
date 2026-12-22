/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.testutil.runner;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * A parallel capable class loader for which additional URLs can be added after construction, and that will force
 * classes from org.mapstruct.at.test.** packages to be loaded with this instance
 *
 * @author Andreas Gudian
 */
final class ModifiableURLClassLoader extends URLClassLoader {

    private static final String ORG_MAPSTRUCT_AP_TEST = "org.mapstruct.ap.test.";

    private static final FilteringParentClassLoader DEFAULT_PARENT_CLASS_LOADER = new FilteringParentClassLoader(
        ORG_MAPSTRUCT_AP_TEST );

    static {
        ClassLoader.registerAsParallelCapable();
    }

    private final ConcurrentMap<URL, URL> addedURLs = new ConcurrentHashMap<>();

    ModifiableURLClassLoader(ClassLoader parent) {
        super( new URL[] { }, parent );
    }

    /**
     * Guards against re-entry while a name is being routed: a delegation to the context class loader can re-enter
     * {@link #loadClass(String, boolean)} of this loader (parent-first delegation of the child loader), and the
     * routing must not start over in that re-entrant call.
     */
    private static final ThreadLocal<Boolean> ROUTING_IN_PROGRESS = new ThreadLocal<>();

    /**
     * Caches, per top level generated test class, whether the whole family of classes that is generated for a mapper
     * (the implementation class and its member classes) must be defined in the shared class loader. All classes of
     * one family must be defined by the same class loader: a package private type or member is only accessible within
     * the runtime package (loader + package name) that declares it, so if a family were split over two loaders, the
     * classes defined elsewhere could not be accessed.
     */
    private static final ConcurrentMap<String, Boolean> FAMILY_IN_SHARED_LOADER = new ConcurrentHashMap<>();

    @Override
    protected Class<?> loadClass( String name, boolean resolve ) throws ClassNotFoundException {
        try {
            return super.loadClass( name, resolve );
        }
        catch ( ClassNotFoundException e ) {
            if ( ROUTING_IN_PROGRESS.get() == null && name.startsWith( ORG_MAPSTRUCT_AP_TEST ) ) {
                return routeTestClassName( name, resolve, e );
            }

            throw e;
        }
    }

    /**
     * Routes the request for a generated test class (an implementation of a mapper) that this loader does not know
     * itself. The class file is fetched from the context class loader, which during a test method is the per-method
     * loader that holds the output directory of the currently running test method.
     * <p>
     * Whether the family of generated classes is defined in this loader or delegated to the context class loader
     * depends on the accessibility requirements of the generated classes: if the generated classes need to access
     * package private types or members of the {@code org.mapstruct.ap.test.} fixtures, the whole family is defined
     * in this loader, so that it shares the runtime package with those fixtures. Otherwise the whole family is
     * delegated to the context class loader, so that each test method gets an implementation defined by its own
     * loader.
     */
    private Class<?> routeTestClassName( String name, boolean resolve, ClassNotFoundException original )
            throws ClassNotFoundException {
        ClassLoader contextClassLoader = Thread.currentThread().getContextClassLoader();
        if ( contextClassLoader == null || contextClassLoader == this ) {
            throw original;
        }

        int memberSeparator = name.indexOf( '$' );
        String topLevelName = memberSeparator < 0 ? name : name.substring( 0, memberSeparator );
        boolean defineInSharedLoader = FAMILY_IN_SHARED_LOADER.computeIfAbsent( topLevelName,
            top -> mustBeInSharedLoader( top, contextClassLoader ) );

        if ( defineInSharedLoader ) {
            byte[] classBytes = classBytesOf( contextClassLoader, name );
            if ( classBytes == null ) {
                throw original;
            }
            return defineInThisLoader( name, classBytes, resolve );
        }

        if ( memberSeparator >= 0 ) {
            // A member class of a family that is defined by a per-method loader. Rethrow the original exception so
            // that the loader that is loading the top level class of the family (the per-method loader) defines the
            // member class itself: a class can only access a package private member of another class if both share
            // the same runtime package, and the runtime package is determined by the defining class loader.
            throw original;
        }

        ROUTING_IN_PROGRESS.set( Boolean.TRUE );
        try {
            return contextClassLoader.loadClass( name );
        }
        finally {
            ROUTING_IN_PROGRESS.remove();
        }
    }

    /**
     * @param className The binary name of a class file
     * @return the bytes of the class file with the given binary name, as found by the given class loader, or
     *         {@code null} if no such class file can be found
     */
    private static byte[] classBytesOf( ClassLoader classLoader, String className ) {
        String resourceName = className.replace( '.', '/' ) + ".class";
        try ( InputStream in = classLoader.getResourceAsStream( resourceName ) ) {
            return in == null ? null : in.readAllBytes();
        }
        catch ( IOException e ) {
            return null;
        }
    }

    /**
     * @param topLevelName The binary name of the top level generated class for a mapper
     * @param contextClassLoader The class loader that can find the generated class files of the test method that
     *        is currently running
     * @return {@code true} if the family of generated classes must be defined in the shared class loader, because
     *         the generated classes need to access package private types or members of the
     *         {@code org.mapstruct.ap.test.} fixtures
     */
    private static boolean mustBeInSharedLoader( String topLevelName, ClassLoader contextClassLoader ) {
        byte[] classBytes = classBytesOf( contextClassLoader, topLevelName );
        return classBytes != null && needsSharedLoader( classBytes, contextClassLoader );
    }

    /**
     * @param classBytes The class file of a generated test class
     * @param contextClassLoader The class loader that can find the generated class files of the test method that
     *        is currently running
     * @return {@code true} if the generated class needs access to package private types or members of the
     *         {@code org.mapstruct.ap.test.} fixtures, which is only possible if the generated class is defined
     *         by the same class loader as those fixtures
     */
    private static boolean needsSharedLoader( byte[] classBytes, ClassLoader contextClassLoader ) {
        ParsedClassFile parsedClassFile = parse( classBytes );

        // The generated class itself declares non-public members: a test class that runs in the shared class
        // loader cannot access them if the generated class is defined by a different class loader.
        if ( !Modifier.isPublic( parsedClassFile.accessFlags ) ) {
            return true;
        }
        for ( int i = 0; i < parsedClassFile.memberCount; i++ ) {
            if ( !"<clinit>".equals( parsedClassFile.memberNames.get( i ) ) &&
                    memberModifierNeedsReload( parsedClassFile.memberAccessFlags.get( i ) ) ) {
                return true;
            }
        }

        // The generated class references a non-public type of the org.mapstruct.ap.test packages.
        for ( String referencedTypeName : parsedClassFile.referencedTypeNames ) {
            if ( isNonPublicTestClass( referencedTypeName ) ) {
                return true;
            }
        }

        // The generated class references a non-public member of a type of the org.mapstruct.ap.test packages.
        for ( String[] referencedMember : parsedClassFile.referencedMembers ) {
            if ( referencesNonPublicTestMember( referencedMember[0], referencedMember[1], contextClassLoader ) ) {
                return true;
            }
        }

        return false;
    }

    private static boolean memberModifierNeedsReload( int mod ) {
        return !( Modifier.isPublic( mod ) || Modifier.isPrivate( mod ) );
    }

    /**
     * @param typeName The binary name of a type
     * @return {@code true} if the type is a non-public type of the {@code org.mapstruct.ap.test.} packages
     */
    private static boolean isNonPublicTestClass( String typeName ) {
        if ( !typeName.startsWith( ORG_MAPSTRUCT_AP_TEST ) ) {
            return false;
        }

        Class<?> type = tryLoadTestClass( typeName );
        return type != null && !Modifier.isPublic( type.getModifiers() );
    }

    /**
     * @param ownerName The binary name of the type that owns a member reference in the constant pool of a generated
     *        class
     * @param memberName The simple name of a method or field
     * @param contextClassLoader The class loader that can find the generated class files of the test method that
     *        is currently running
     * @return {@code true} if the JVM resolves the member reference to a non-public member of a type of the
     *         {@code org.mapstruct.ap.test.} packages, which can only be accessed if the generated class is
     *         defined by the same class loader as that type
     */
    private static boolean referencesNonPublicTestMember( String ownerName, String memberName,
            ClassLoader contextClassLoader ) {
        if ( !ownerName.startsWith( ORG_MAPSTRUCT_AP_TEST ) ) {
            return false;
        }

        Class<?> ownerType = tryLoadTestClass( ownerName );
        if ( ownerType != null ) {
            return fixtureHierarchyHasNonPublicMember( ownerType, memberName );
        }

        // The owner of the member reference is a generated class that the application class loader cannot load:
        // it is defined by the same class loader as the class that references it, so its own members can always
        // be accessed. But the JVM resolves a member reference by walking the hierarchy of the owner, and an
        // ancestor of the owner may be a fixture class that is defined by the shared class loader and declares
        // non-public members: the generated code of a mapper frequently calls a non-public method that is
        // inherited from an abstract mapper fixture.
        return generatedHierarchyHasNonPublicMember( ownerName, memberName, contextClassLoader, new HashSet<>() );
    }

    /**
     * @param typeName The binary name of a type
     * @return the type with the given binary name, or {@code null} if the application class loader cannot load it
     */
    private static Class<?> tryLoadTestClass( String typeName ) {
        try {
            return Class.forName( typeName, false, ModifiableURLClassLoader.class.getClassLoader() );
        }
        catch ( ClassNotFoundException e ) {
            // A type that cannot be loaded with the application class loader is a generated type that is not part
            // of the test fixtures.
            return null;
        }
    }

    /**
     * @param type A fixture type
     * @param memberName The simple name of a method, field or constructor
     * @return {@code true} if the type or one of its superclasses declares a non-public member with the given name
     */
    private static boolean fixtureHierarchyHasNonPublicMember( Class<?> type, String memberName ) {
        for ( Class<?> currentType = type; currentType != null; currentType = currentType.getSuperclass() ) {
            if ( hasNonPublicMemberWithName( currentType, memberName ) ) {
                return true;
            }
        }
        return false;
    }

    /**
     * @param typeName The binary name of a generated type
     * @param memberName The simple name of a method, field or constructor
     * @param contextClassLoader The class loader that can find the generated class files of the test method that
     *        is currently running
     * @param visited The names of the types whose hierarchy has already been walked
     * @return {@code true} if the hierarchy of the generated type with the given name contains a non-public member
     *         with the given name
     */
    private static boolean generatedHierarchyHasNonPublicMember( String typeName, String memberName,
            ClassLoader contextClassLoader, Set<String> visited ) {
        if ( !visited.add( typeName ) ) {
            return false;
        }

        Class<?> type = tryLoadTestClass( typeName );
        if ( type != null ) {
            return fixtureHierarchyHasNonPublicMember( type, memberName );
        }

        byte[] classBytes = classBytesOf( contextClassLoader, typeName );
        if ( classBytes == null ) {
            return false;
        }

        String superClassName = parse( classBytes ).superClassName;
        return superClassName != null && generatedHierarchyHasNonPublicMember( superClassName, memberName,
            contextClassLoader, visited );
    }

    /**
     * @param type A type
     * @param memberName The simple name of a method, field or constructor
     * @return {@code true} if the type itself declares a non-public member with the given name
     */
    private static boolean hasNonPublicMemberWithName( Class<?> type, String memberName ) {
        if ( "<init>".equals( memberName ) ) {
            for ( Constructor<?> constructor : type.getDeclaredConstructors() ) {
                if ( !Modifier.isPublic( constructor.getModifiers() ) ) {
                    return true;
                }
            }
        }
        else {
            for ( Method method : type.getDeclaredMethods() ) {
                if ( method.getName().equals( memberName ) && !Modifier.isPublic( method.getModifiers() ) ) {
                    return true;
                }
            }
            for ( Field field : type.getDeclaredFields() ) {
                if ( field.getName().equals( memberName ) && !Modifier.isPublic( field.getModifiers() ) ) {
                    return true;
                }
            }
        }
        return false;
    }

    private Class<?> defineInThisLoader( String name, byte[] classBytes, boolean resolve ) {
        ROUTING_IN_PROGRESS.set( Boolean.TRUE );
        try {
            synchronized ( ModifiableURLClassLoader.class ) {
                Class<?> alreadyDefined = findLoadedClass( name );
                if ( alreadyDefined != null ) {
                    return alreadyDefined;
                }

                Class<?> defined = defineClass( name, classBytes, 0, classBytes.length );
                if ( resolve ) {
                    resolveClass( defined );
                }

                return defined;
            }
        }
        finally {
            ROUTING_IN_PROGRESS.remove();
        }
    }

    /**
     * Parses the parts of a class file that are needed to decide whether the class needs access to package private
     * types or members of the test fixtures: the access flags of the class and of its fields and methods, the names
     * of all classes referenced in the constant pool, and the type and member names of all method and field
     * references in the constant pool.
     */
    private static ParsedClassFile parse( byte[] b ) {
        ParsedClassFile result = new ParsedClassFile();
        int pos = 8; // magic (4) + minor and major version (4)
        int constantPoolCount = readUnsignedShort( b, pos );
        pos += 2;
        // The constant pool is indexed from 1. Entries that take two slots (long, double) leave a null placeholder.
        Object[] constantPool = new Object[constantPoolCount];
        List<Integer> classIndices = new ArrayList<>();
        List<int[]> referenceIndices = new ArrayList<>();
        for ( int i = 1; i < constantPoolCount; i++ ) {
            int tag = b[pos++] & 0xff;
            switch ( tag ) {
                case 1:  // Utf8
                    int length = readUnsignedShort( b, pos );
                    pos += 2;
                    constantPool[i] = new String( b, pos, length, StandardCharsets.UTF_8 );
                    pos += length;
                    break;
                case 7: // Class
                    constantPool[i] = readUnsignedShort( b, pos );
                    pos += 2;
                    classIndices.add( i );
                    break;
                case 3: // Integer
                case 4: // Float
                    pos += 4;
                    break;
                case 5: // Long
                case 6: // Double
                    pos += 8;
                    i++; // takes two constant pool slots
                    break;
                case 8: // String
                case 16: // MethodType
                case 19: // Module
                case 20: // Package
                    pos += 2;
                    break;
                case 9: // Fieldref
                case 10: // Methodref
                case 11: // InterfaceMethodref
                    int classIndex = readUnsignedShort( b, pos );
                    int nameAndTypeIndex = readUnsignedShort( b, pos + 2 );
                    pos += 4;
                    referenceIndices.add( new int[] { classIndex, nameAndTypeIndex } );
                    break;
                case 12: // NameAndType
                    constantPool[i] = new int[] { readUnsignedShort( b, pos ), readUnsignedShort( b, pos + 2 ) };
                    pos += 4;
                    break;
                case 15: // MethodHandle
                    pos += 3;
                    break;
                case 17: // Dynamic
                case 18: // InvokeDynamic
                    pos += 4;
                    break;
                default:
                    throw new IllegalArgumentException( "Unknown constant pool tag " + tag );
            }
        }

        // Resolve the class entries: each class entry holds the index of the Utf8 entry with the class name.
        // Class files allow forward references, so this can only happen once the whole pool has been parsed.
        for ( int classIndex : classIndices ) {
            constantPool[classIndex] = constantPool[(Integer) constantPool[classIndex]];
            result.referencedTypeNames.add( toBinaryName( (String) constantPool[classIndex] ) );
        }
        for ( int[] referenceIndex : referenceIndices ) {
            String typeName = toBinaryName( (String) constantPool[referenceIndex[0]] );
            int[] nameAndType = (int[]) constantPool[referenceIndex[1]];
            result.referencedMembers.add( new String[] { typeName, (String) constantPool[nameAndType[0]] } );
        }

        result.accessFlags = readUnsignedShort( b, pos );
        pos += 2;
        int thisClassIndex = readUnsignedShort( b, pos );
        pos += 2;
        int superClassIndex = readUnsignedShort( b, pos );
        pos += 2;
        result.thisClassName = toBinaryName( (String) constantPool[thisClassIndex] );
        result.superClassName = superClassIndex == 0 ? null : toBinaryName( (String) constantPool[superClassIndex] );
        int interfaceCount = readUnsignedShort( b, pos );
        pos += 2;
        pos += 2 * interfaceCount;

        int fieldCount = readUnsignedShort( b, pos );
        pos += 2;
        for ( int i = 0; i < fieldCount; i++ ) {
            result.memberAccessFlags.add( readUnsignedShort( b, pos ) );
            pos += 2;
            int nameIndex = readUnsignedShort( b, pos );
            pos += 2;
            pos += 2; // descriptor_index
            pos = skipAttributes( b, pos );
            result.memberNames.add( (String) constantPool[nameIndex] );
            result.memberCount++;
        }

        int methodCount = readUnsignedShort( b, pos );
        pos += 2;
        for ( int i = 0; i < methodCount; i++ ) {
            result.memberAccessFlags.add( readUnsignedShort( b, pos ) );
            pos += 2;
            int nameIndex = readUnsignedShort( b, pos );
            pos += 2;
            pos += 2; // descriptor_index
            pos = skipAttributes( b, pos );
            result.memberNames.add( (String) constantPool[nameIndex] );
            result.memberCount++;
        }

        return result;
    }

    private static int skipAttributes( byte[] b, int pos ) {
        int attributeCount = readUnsignedShort( b, pos );
        pos += 2;
        for ( int i = 0; i < attributeCount; i++ ) {
            pos += 2; // attribute_name_index
            int length = readUnsignedInt( b, pos );
            pos += 4;
            pos += length;
        }
        return pos;
    }

    /**
     * @param internalName A class name in the internal form used by the class file (slashes instead of dots),
     *        possibly an array descriptor
     * @return The class name in its binary form (dots instead of slashes), with array descriptors reduced to the
     *         element type
     */
    private static String toBinaryName( String internalName ) {
        String name = internalName;
        int dimensions = 0;
        while ( dimensions < name.length() && name.charAt( dimensions ) == '[' ) {
            dimensions++;
        }
        if ( dimensions > 0 ) {
            name = name.substring( dimensions );
            if ( name.startsWith( "L" ) && name.endsWith( ";" ) ) {
                name = name.substring( 1, name.length() - 1 );
            }
        }
        return name.replace( '/', '.' );
    }

    private static int readUnsignedShort( byte[] b, int pos ) {
        return ( ( b[pos] & 0xff ) << 8 ) | ( b[pos + 1] & 0xff );
    }

    private static int readUnsignedInt( byte[] b, int pos ) {
        return ( ( b[pos] & 0xff ) << 24 ) | ( ( b[pos + 1] & 0xff ) << 16 ) |
            ( ( b[pos + 2] & 0xff ) << 8 ) | ( b[pos + 3] & 0xff );
    }

    /**
     * The parsed parts of a generated class file that determine whether it needs access to package private types
     * or members of the test fixtures.
     */
    private static final class ParsedClassFile {
        private int accessFlags;
        private String thisClassName;
        private String superClassName;
        private int memberCount;
        private final List<Integer> memberAccessFlags = new ArrayList<>();
        private final List<String> memberNames = new ArrayList<>();
        private final List<String> referencedTypeNames = new ArrayList<>();
        private final List<String[]> referencedMembers = new ArrayList<>();
    }

    ModifiableURLClassLoader() {
        this( DEFAULT_PARENT_CLASS_LOADER );
    }

    @Override
    protected void addURL(URL url) {
        if ( addedURLs.putIfAbsent( url, url ) == null ) {
            super.addURL( url );
        }
    }

    ModifiableURLClassLoader withOriginsOf(Collection<Class<?>> classes) {
        for ( Class<?> c : classes ) {
            withOriginOf( c );
        }

        return this;
    }

    ModifiableURLClassLoader withOriginOf(Class<?> clazz) {
        String classFileName = clazz.getName().replace( ".", "/" ) + ".class";
        URL classResource = clazz.getClassLoader().getResource( classFileName );
        String fullyQualifiedUrl = classResource.toExternalForm();
        String basePath = fullyQualifiedUrl.substring( 0, fullyQualifiedUrl.length() - classFileName.length() );

        return withURL( basePath );
    }

    ModifiableURLClassLoader withPaths(Collection<String> baseUrls) {
        for ( String baseUrl : baseUrls ) {
            withPath( baseUrl );
        }

        return this;
    }

    ModifiableURLClassLoader withURL(String baseUrl) {
        try {
            addURL( new URL( baseUrl ) );
        }
        catch ( MalformedURLException e ) {
            throw new RuntimeException( e );
        }

        return this;
    }

    ModifiableURLClassLoader withPath(String path) {
        try {
            addURL( new File( path ).toURI().toURL() );
        }
        catch ( MalformedURLException e ) {
            throw new RuntimeException( e );
        }

        return this;
    }

}
