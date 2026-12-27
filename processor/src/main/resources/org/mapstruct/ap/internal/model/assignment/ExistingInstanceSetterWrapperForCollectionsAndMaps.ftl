<#--

    Copyright MapStruct Authors.

    Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0

-->
<#-- @ftlvariable name="" type="org.mapstruct.ap.internal.model.assignment.ExistingInstanceSetterWrapperForCollectionsAndMaps" -->
<#import "../macro/CommonMacros.ftl" as lib>
<@lib.sourceLocalVarAssignment/>
<@lib.handleExceptions>
  if ( ${ext.targetBeanName}.${ext.targetReadAccessorName} != null ) {
      <@lib.nullHandling handling=existingTargetNullHandling variableType=nullCheckLocalVarType variableName=(existingTargetNullHandling.valueCheck??)?then( nullCheckLocalVarName, "" )>
      ${ext.targetBeanName}.${ext.targetReadAccessorName}.clear();
      ${ext.targetBeanName}.${ext.targetReadAccessorName}.<#if ext.targetType.collectionType>addAll<#else>putAll</#if>( <#if existingTargetNullHandling.valueCheck??>${nullCheckLocalVarName}<#else><@lib.handleAssignment/></#if> );
      </@lib.nullHandling>
  }
  else {
      <@callTargetWriteAccessor/>
  }
</@lib.handleExceptions>
<#--
  assigns the target via the regular target write accessor (usually the setter)
-->
<#macro callTargetWriteAccessor>
  <@lib.nullHandling handling=nullHandling variableType=nullCheckLocalVarType variableName=(directAssignment || nullHandling.valueCheck??)?then( nullCheckLocalVarName, "" )>
    ${ext.targetBeanName}.${ext.targetWriteAccessorName}<@lib.handleWrite><#if directAssignment><@wrapLocalVarInCollectionInitializer/><#else><#if nullHandling.valueCheck??>${nullCheckLocalVarName}<#else><@lib.handleAssignment/></#if></#if></@lib.handleWrite>;
  </@lib.nullHandling>
</#macro>
<#--
  wraps the local variable in a collection initializer (new collection, or EnumSet.copyOf)
-->
<#macro wrapLocalVarInCollectionInitializer><@compress single_line=true>
    <#if enumSet>
      EnumSet.copyOf( ${nullCheckLocalVarName} )
    <#else>
      <@includeModel object=newInstance/>( ${nullCheckLocalVarName} )
    </#if>
</@compress></#macro>