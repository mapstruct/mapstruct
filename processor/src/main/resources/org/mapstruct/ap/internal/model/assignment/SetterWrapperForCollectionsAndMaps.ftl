<#--

    Copyright MapStruct Authors.

    Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0

-->
<#-- @ftlvariable name="" type="org.mapstruct.ap.internal.model.assignment.SetterWrapperForCollectionsAndMaps" -->
<#import "../macro/CommonMacros.ftl" as lib>
<@lib.sourceLocalVarAssignment/>
<@lib.handleExceptions>
  <@callTargetWriteAccessor/>
</@lib.handleExceptions>
<#--
  assigns the target via the regular target write accessor (usually the setter)
-->
<#macro callTargetWriteAccessor>
  <@lib.nullHandling handling=nullHandling variableType=nullCheckLocalVarType variableName=nullCheckLocalVarNeeded?then( nullCheckLocalVarName, "" )>
      <#if ext.targetBeanName?has_content>${ext.targetBeanName}.</#if>${ext.targetWriteAccessorName}<@lib.handleWrite><#if copy><@lib.copyCollection variableName=nullCheckLocalVarName/><#elseif nullHandling.valueCheck??>${nullCheckLocalVarName}<#else><@lib.handleAssignment/></#if></@lib.handleWrite>;
  </@lib.nullHandling>
</#macro>
