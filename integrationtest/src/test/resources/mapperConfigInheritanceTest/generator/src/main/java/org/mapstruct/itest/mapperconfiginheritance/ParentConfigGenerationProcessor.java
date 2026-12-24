/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.itest.mapperconfiginheritance;

import java.io.IOException;
import java.io.Writer;
import java.util.Set;
import javax.annotation.processing.AbstractProcessor;
import javax.annotation.processing.RoundEnvironment;
import javax.annotation.processing.SupportedAnnotationTypes;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.TypeElement;

@SupportedAnnotationTypes("*")
public class ParentConfigGenerationProcessor extends AbstractProcessor {

    private static final String USAGE_PACKAGE = "org.mapstruct.itest.mapperconfiginheritance.usage";

    private boolean generated;

    @Override
    public SourceVersion getSupportedSourceVersion() {
        return SourceVersion.latestSupported();
    }

    @Override
    public boolean process(Set<? extends TypeElement> annotations, RoundEnvironment roundEnv) {
        if ( !generated && !roundEnv.processingOver() ) {
            try ( Writer parent = createSource( "GeneratedParent" ); Writer base = createSource( "GeneratedBase" ) ) {
                parent.write( "package " + USAGE_PACKAGE + ";\n" );
                parent.write( "import org.mapstruct.MapperConfig;\n" );
                parent.write( "import org.mapstruct.itest.mapperconfiginheritance.base.LibraryConfig;\n" );
                parent.write( "@MapperConfig(config = LibraryConfig.class)\n" );
                parent.write( "public interface GeneratedParent {}\n" );

                base.write( "package " + USAGE_PACKAGE + ";\n" );
                base.write( "import org.mapstruct.Mapping;\n" );
                base.write( "import org.mapstruct.itest.mapperconfiginheritance.base.Payment;\n" );
                base.write( "import org.mapstruct.itest.mapperconfiginheritance.base.PaymentDto;\n" );
                base.write( "public abstract class GeneratedBase {\n" );
                base.write( "    @Mapping(target = \"paymentId\", source = \"id\")\n" );
                base.write( "    public abstract PaymentDto template(Payment source);\n" );
                base.write( "}\n" );
            }
            catch ( IOException e ) {
                throw new RuntimeException( e );
            }
            generated = true;
        }
        return false;
    }

    private Writer createSource(String name) throws IOException {
        return processingEnv.getFiler().createSourceFile( USAGE_PACKAGE + "." + name ).openWriter();
    }
}
