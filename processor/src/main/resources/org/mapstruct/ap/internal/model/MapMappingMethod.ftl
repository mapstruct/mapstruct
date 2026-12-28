<#--

    Copyright MapStruct Authors.

    Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0

-->
<#-- @ftlvariable name="" type="org.mapstruct.ap.internal.model.MapMappingMethod" -->
<#import "macro/CommonMacros.ftl" as lib>
<#list annotations as annotation>
    <#nt><@includeModel object=annotation/>
</#list>
<#lt>${accessibility.keyword} <@includeModel object=returnType typeAnnotation=typeAnnotation/> ${name}(<#list parameters as param><@includeModel object=param/><#if param_has_next>, </#if></#list>)<@throws/> {
    <#list beforeMappingReferencesWithoutMappingTarget as callback>
    	<@includeModel object=callback targetBeanName=resultName targetType=resultType/>
    	<#if !callback_has_next>

    	</#if>
    </#list>
    <#if sourceParameterPresenceCheck??>
    if ( <@includeModel object=sourceParameterPresenceCheck.negate() /> ) {
        <#if !mapNullToDefault>
            return<#if returnType.name != "void"> <#if existingInstanceMapping>${resultName}<#else>null</#if></#if>;
        <#else>
            <#if existingInstanceMapping>
                 ${resultName}.clear();
                 return<#if returnType.name != "void"> ${resultName}</#if>;
            <#else>
                 return <@includeModel object=iterableCreation useSizeIfPossible=false/>;
            </#if>
        </#if>
    }
    </#if>

    <#if existingInstanceMapping>
        ${resultName}.clear();
    <#else>
        <@includeModel object=resultType /> ${resultName} = <@includeModel object=iterableCreation useSizeIfPossible=true/>;
    </#if>

    <#list beforeMappingReferencesWithMappingTarget as callback>
        <@includeModel object=callback targetBeanName=resultName targetType=resultType/>
        <#if !callback_has_next>

        </#if>
    </#list>
    <#-- Once #148 has been addressed, the simple name of Map.Entry can be used -->
    for ( java.util.Map.Entry<<#list sourceElementTypes as typeParameter><@includeModel object=typeParameter /><#if typeParameter_has_next>, </#if></#list>> ${entryVariableName} : ${sourceParameter.name}.entrySet() ) {
    <#-- key: a null source key is put as null key into the target map instead of the entry being skipped -->
        <#if keyMappings??>
        <@includeModel object=resultElementTypes[0].typeBound/> ${keyVariableName};
        if ( this.${keyMappings.variableName}.containsKey( ${entryVariableName}.getKey() ) ) {
            ${keyVariableName} = this.${keyMappings.variableName}.get( ${entryVariableName}.getKey() );
        }
        else {
            <#if keyAssignment.needsParameterNullCheck()>
            ${keyVariableName} = null;
            if ( ${keyAssignment.sourceReference} != null ) {
                <@includeModel object=keyAssignment
                           targetWriteAccessorName=keyVariableName
                           targetType=resultElementTypes[0].typeBound
                           isTargetDefined=true/>
            }
            <#else>
            <@includeModel object=keyAssignment
                       targetWriteAccessorName=keyVariableName
                       targetType=resultElementTypes[0].typeBound
                       isTargetDefined=true/>
            </#if>
        }
        <#else>
        <#if keyAssignment.needsParameterNullCheck()>
        <@includeModel object=resultElementTypes[0].typeBound/> ${keyVariableName} = null;
        if ( ${keyAssignment.sourceReference} != null ) {
            <@includeModel object=keyAssignment
                       targetWriteAccessorName=keyVariableName
                       targetType=resultElementTypes[0].typeBound
                       isTargetDefined=true/>
        }
        <#else>
        <@includeModel object=keyAssignment
                   targetWriteAccessorName=keyVariableName
                   targetType=resultElementTypes[0].typeBound/>
        </#if>
        </#if>
    <#-- value -->
        <@lib.handleVariableNullCheck valueAssignment.needsParameterNullCheck() valueAssignment.sourceReference>
        <@includeModel object=valueAssignment
                   targetWriteAccessorName=valueVariableName
                   targetType=resultElementTypes[1].typeBound/>
        ${resultName}.put( ${keyVariableName}, ${valueVariableName} );
        </@lib.handleVariableNullCheck>
        <#-- A null source value is put as null into the target map instead of the entry being skipped. -->
        <#if defaultValueAssignment??>
        else {
            ${resultName}.put( ${keyVariableName}, <@includeModel object=defaultValueAssignment/> );
        }
        </#if>
    }
    <#list afterMappingReferences as callback>
    	<#if callback_index = 0>

    	</#if>
    	<@includeModel object=callback targetBeanName=resultName targetType=resultType/>
    </#list>
    <#if returnType.name != "void">

        return ${resultName};
    </#if>
}
<#macro throws>
    <#if (thrownTypes?size > 0)><#lt> throws </#if><@compress single_line=true>
        <#list thrownTypes as exceptionType>
            <@includeModel object=exceptionType/>
            <#if exceptionType_has_next>, </#if><#t>
        </#list>
    </@compress>
</#macro>