/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.internal.model.source;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.Modifier;

import org.mapstruct.ap.internal.model.common.Parameter;
import org.mapstruct.ap.internal.model.common.Type;
import org.mapstruct.ap.internal.util.FormattingMessager;
import org.mapstruct.ap.internal.util.Strings;

/**
 * A mapper method or configuration prototype considered for mapping inheritance.
 * A raw prototype with specializations is resolved only if selected for inheritance.
 */
public final class InheritanceCandidate {

    private final ExecutableElement executable;
    private final List<Parameter> sourceParameters;
    private final Type resultType;
    private final Set<ExecutableElement> specializations;
    private final String rawSignature;
    private SourceMethod method;
    private Function<FormattingMessager, SourceMethod> methodFactory;

    public static InheritanceCandidate forMethod(SourceMethod method) {
        return new InheritanceCandidate( method );
    }

    public static InheritanceCandidate forRawPrototype(ExecutableElement executable, List<Parameter> parameters,
                                                       Type returnType, Set<ExecutableElement> specializations,
                                                       Function<FormattingMessager, SourceMethod> methodFactory) {
        return new InheritanceCandidate( executable, parameters, returnType, specializations, methodFactory );
    }

    private InheritanceCandidate(SourceMethod method) {
        this.executable = method.getExecutable();
        this.sourceParameters = method.getSourceParameters();
        this.resultType = method.getResultType();
        this.specializations = Collections.emptySet();
        this.method = method;
        this.rawSignature = null;
    }

    private InheritanceCandidate(ExecutableElement executable, List<Parameter> parameters, Type returnType,
                                 Set<ExecutableElement> specializations,
                                 Function<FormattingMessager, SourceMethod> methodFactory) {
        this.executable = executable;
        this.sourceParameters = Parameter.getSourceParameters( parameters );
        Parameter target = Parameter.getMappingTargetParameter( parameters );
        this.resultType = target == null ? returnType : target.getType();
        this.specializations = specializations;
        this.methodFactory = methodFactory;
        this.rawSignature = returnType + " " + getName() + "(" + Strings.join( parameters, ", " ) + ")";
    }

    public String getName() {
        return executable.getSimpleName().toString();
    }

    public SourceMethod getResolvedMethod() {
        return method;
    }

    public SourceMethod resolve(FormattingMessager messager) {
        if ( methodFactory != null ) {
            method = methodFactory.apply( messager );
            // A failed validation returns null and must not report the same error again.
            methodFactory = null;
        }
        return method;
    }

    boolean isInheritable() {
        return executable.getModifiers().contains( Modifier.ABSTRACT );
    }

    List<Parameter> getSourceParameters() {
        return sourceParameters;
    }

    Type getResultType() {
        return resultType;
    }

    public static List<InheritanceCandidate> forAutoInheritance(SourceMethod method,
                                                               List<InheritanceCandidate> prototypes) {
        List<InheritanceCandidate> result = prototypes;
        for ( InheritanceCandidate prototype : prototypes ) {
            if ( prototype.isShadowedRawPrototype( method, prototypes ) ) {
                if ( result == prototypes ) {
                    result = new ArrayList<>( prototypes );
                }
                result.remove( prototype );
            }
        }
        return result;
    }

    // A nested @InheritConfiguration may need the erased signature even when the outer method does not.
    public static void removeShadowedRawPrototypes(SourceMethod method, List<InheritanceCandidate> candidates) {
        if ( candidates.isEmpty() || candidates.stream().noneMatch( InheritanceCandidate::isRawFallback ) ) {
            return;
        }

        Set<ExecutableElement> shadowedOrSeen = new HashSet<>();
        for ( InheritanceCandidate candidate : candidates ) {
            if ( candidate.isShadowedRawPrototype( method, candidates ) ) {
                shadowedOrSeen.add( candidate.executable );
            }
        }
        // A mapper method can see the same fallback both directly and through the calling method.
        candidates.removeIf( candidate -> candidate.isRawFallback() && !shadowedOrSeen.add( candidate.executable ) );
    }

    private boolean isRawFallback() {
        return !specializations.isEmpty();
    }

    private boolean isShadowedRawPrototype(SourceMethod current, List<InheritanceCandidate> candidates) {
        if ( !isRawFallback() ) {
            return false;
        }
        // A prototype resolving its own @InheritConfiguration is excluded from its forward candidates.
        return specializations.contains( current.getExecutable() ) || candidates.stream().anyMatch(
            candidate -> candidate != this && specializations.contains( candidate.executable )
        );
    }

    @Override
    public String toString() {
        return method == null ? rawSignature : method.toString();
    }
}
