<#--

    Copyright MapStruct Authors.

    Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0

-->
<#--
  macro: handleSourceReferenceNullCheck

  purpose: macro surrounds nested with either a source presence checker or a null check. It acts directly on the
           source reference. It adds an else clause with the default assigment when applicable.

           requires: caller to implement boolean:getIncludeSourceNullCheck()
-->
<#-- @ftlvariable name="ext" type="java.util.Map" -->
<#-- @ftlvariable name="ext.targetType" type="org.mapstruct.ap.internal.model.common.Type" -->
<#macro handleSourceReferenceNullCheck>
    <#if sourcePresenceCheckerReference??>
        if ( <@includeModel object=sourcePresenceCheckerReference
               targetPropertyName=ext.targetPropertyName
               sourcePropertyName=ext.sourcePropertyName
               targetType=ext.targetType/> ) {
            <#nested>
        }
        <@elseDefaultAssignment/>
    <#elseif includeSourceNullCheck || ext.defaultValueAssignment??>
        if ( <#if sourceLocalVarName??>${sourceLocalVarName}<#else>${sourceReference}</#if><#if sourceType.optionalType>.isPresent()<#else> != null</#if> ) {
            <#nested>
        }
        <@elseDefaultAssignment/>
    <#else>
        <#nested>
    </#if>
</#macro>
<#--
  macro: nullCheckWithElseDefaultAssignment

  purpose: macro surrounds the nested code with `if ( variableName != null )` and adds an else
           clause with the default assignment when applicable (see elseDefaultAssignment). When
           needsNullCheck is false, the nested code is emitted unconditionally and no else default
           assignment is generated.

  parameters: needsNullCheck: whether to emit the null check
              variableName:   the variable to check for null

  requires: caller to satisfy the contract of elseDefaultAssignment (ext.defaultValueAssignment,
            setExplicitlyToDefault/setExplicitlyToNull, ext.targetWriteAccessorName, ...)
-->
<#macro nullCheckWithElseDefaultAssignment needsNullCheck variableName>
    <#if needsNullCheck >
        if ( ${variableName} != null ) {
            <#nested>
        }
        <@elseDefaultAssignment/>
    <#else>
        <#nested>
    </#if>
</#macro>
<#--
    local macro related to handleSourceReferenceNullCheck
    note: the <#elseif setExplicitlyToDefault || setExplicitlyToNull> is only relevant for update mappings
          the default value takes precedence
-->
<#macro elseDefaultAssignment>
    <#if ext.defaultValueAssignment?? >
      else {
        <@handeDefaultAssigment/>
      }
    <#elseif (setExplicitlyToDefault!false) || (setExplicitlyToNull!false)>
      else {
        <#if ext.targetBeanName?has_content>${ext.targetBeanName}.</#if>${ext.targetWriteAccessorName}<@lib.handleWrite><#if setExplicitlyToDefault><@lib.initTargetObject/><#else><#if mustCastForNull!false>(<@includeModel object=ext.targetType/>) </#if>${ext.targetType.null}</#if></@lib.handleWrite>;
      }
    </#if>
</#macro>
<#--
  macro: handleLocalVarNullCheck

  purpose: macro surrounds nested with either a source presence checker, an Optional#isPresent() check
           (when the source is an Optional, so the local var assignment doesn't call Optional#get() on an
           empty Optional), or a null check. It always uses a local variable. Note that the local variable
           assignemnt is inside the IF statement for the source presence check. Note also, that the else
           clause is added when applicable (see elseDefaultAssignment).

           requires: caller to implement String:getNullCheckLocalVarName()
                     caller to implement Type:getNullCheckLocalVarType()
-->
<#macro handleLocalVarNullCheck needs_explicit_local_var>
  <#if sourcePresenceCheckerReference??>
    if ( <@includeModel object=sourcePresenceCheckerReference
           targetType=ext.targetType
           sourcePropertyName=ext.sourcePropertyName
           targetPropertyName=ext.targetPropertyName /> ) {
      <#if needs_explicit_local_var>
        <@includeModel object=nullCheckLocalVarType/> ${nullCheckLocalVarName} = <@lib.handleAssignment/>;
        <#nested>
      <#else>
        <#nested>
      </#if>
    }
  <#elseif (sourceType.optionalType)!false>
    if ( <#if sourceLocalVarName??>${sourceLocalVarName}<#else>${sourceReference}</#if>.isPresent() ) {
      <@includeModel object=nullCheckLocalVarType/> ${nullCheckLocalVarName} = <@lib.handleAssignment/>;
      <#nested>
    }
  <#else>
    <@includeModel object=nullCheckLocalVarType/> ${nullCheckLocalVarName} = <@lib.handleAssignment/>;
    if ( ${nullCheckLocalVarName} != null ) {
      <#nested>
    }
  </#if>
  <@elseDefaultAssignment/>
</#macro>

<#--
  macro: handleVariableNullCheck

  purpose: macro surrounds the nested code with `if ( variableName != null )` when needsCheck is
           true; otherwise emits the nested code as-is. Used by container mappings (iterable/map)
           to respect the element assignment's needsParameterNullCheck.

  parameters: needsCheck:   whether to emit the null check
              variableName: the variable to check for null
-->
<#macro handleVariableNullCheck needsCheck variableName>
<#if needsCheck>
    if ( ${variableName} != null ) {
        <#nested>
    }
<#else>
    <#nested>
</#if>
</#macro>
<#--
    Gives the value that needs to be assigned. If there is a sourcePresenceCheckerReference then a direct
    lib.handleAssignment is done, otherwise nullCheckLocalVarName is used.

    requires:        caller to implement String:getNullCheckLocalVarName()
-->
<#macro handleWithAssignmentOrNullCheckVar><#if sourcePresenceCheckerReference??><@lib.handleAssignment/><#else>${nullCheckLocalVarName}</#if></#macro>
<#--
  macro: handleExceptions

  purpose: Includes the try - catch clauses around the nested code.
-->
<#macro handleExceptions>
  <#if (thrownTypes?size == 0) >
        <#nested>
  <#else>
        try {
            <#nested>
        }
        <@compress single_line=true>catch (
            <#list thrownTypes as exceptionType>
                <#if exceptionType_index &gt; 0> | </#if>
                <@includeModel object=exceptionType/>
            </#list>
            e ) {
        </@compress>

            throw new RuntimeException( e );
        }
  </#if>
</#macro>
<#--
Performs a standard assignment.
-->
<#macro handleAssignment>
    <@includeModel object=assignment
               targetBeanName=ext.targetBeanName
               existingInstanceMapping=ext.existingInstanceMapping
               targetReadAccessorName=ext.targetReadAccessorName
               targetWriteAccessorName=ext.targetWriteAccessorName
               targetPropertyName=ext.targetPropertyName
               targetType=ext.targetType/>
</#macro>
<#--
Performs a default assignment with a default value.
-->
<#macro handeDefaultAssigment>
    <@includeModel object=ext.defaultValueAssignment
               targetBeanName=ext.targetBeanName
               existingInstanceMapping=ext.existingInstanceMapping
               targetReadAccessorName=ext.targetReadAccessorName
               targetWriteAccessorName=ext.targetWriteAccessorName
               targetPropertyName=ext.targetPropertyName
               targetType=ext.targetType
               defaultValue=ext.defaultValue/>
</#macro>
<#--
  macro: handleWrite

  purpose: To handle the writing to a field or using a method. The line is not closed with ';'
-->
<#macro handleWrite><#if fieldAssignment> = <#nested><#else>( <#nested> )</#if></#macro>

<#--
  macro: handleWriteAccesing

  purpose: To handle accesing the write target type
-->
<#macro handleWriteAccesing><#if fieldAssignment><#else>()</#if></#macro>
<#--
  macro: initTargetObject

  purpose: To factorize or construct a new target object
-->
<#macro initTargetObject><@compress single_line=true>
    <#if factoryMethod??>
        <@includeModel object=factoryMethod targetType=ext.targetType/>
    <#else>
        <@constructTargetObject targetType=ext.targetType/>
    </#if>
</@compress></#macro>
<#--
-->
<#macro constructArrayType targetType targetSize><@compress single_line=true>
    <#assign targetTypeString><@includeModel object=targetType raw=true/></#assign>
    new ${targetTypeString?keep_before("[")}[${targetSize}]${targetTypeString?keep_after("]")}
</@compress></#macro>
<#--
  macro: constructTargetObject

  purpose: Either call the constructor of the target object directly or of the implementing type.
           Emits the diamond operator for generic types so type-arguments are inferred from the
           assignment context.
-->
<#-- @ftlvariable name="targetType" type="org.mapstruct.ap.internal.model.common.Type" -->
<#macro constructTargetObject targetType><@compress single_line=true>
    <#if targetType.implementationType??>
        new <@includeModel object=targetType.implementationType raw=true/><#if targetType.implementationType.typeParameters?size != 0><></#if>()
    <#elseif targetType.enumSet>
        <@includeModel object=targetType raw=true/>.noneOf( <@includeModel object=targetType.typeParameters[0] raw=true/>.class )
    <#elseif targetType.arrayType>
        <@constructArrayType targetType=targetType targetSize=0/>
    <#elseif targetType.sensibleDefault??>
        ${targetType.sensibleDefault}
    <#elseif targetType.optionalType>
        <@includeModel object=targetType.asRawType()/>.of( <@constructTargetObject targetType=targetType.optionalBaseType/> )
    <#else>
        new <@includeModel object=targetType raw=true/><#if targetType.typeParameters?size != 0><></#if>()
    </#if>
</@compress></#macro>
<#--
  macro: sourceLocalVarAssignment

  purpose: assignment for source local variables. The sourceLocalVarName replaces the sourceReference in the
           assignmentcall.
-->
<#-- @ftlvariable name="" type="org.mapstruct.ap.internal.model.common.Assignment" -->
<#macro sourceLocalVarAssignment>
    <#if sourceLocalVarName??>
      <@includeModel object=sourceType/> ${sourceLocalVarName} = ${sourceReference};
    </#if>
</#macro>