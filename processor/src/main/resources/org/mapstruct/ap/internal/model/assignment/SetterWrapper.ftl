<#--

    Copyright MapStruct Authors.

    Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0

-->
<#-- @ftlvariable name="" type="org.mapstruct.ap.internal.model.assignment.SetterWrapper" -->
<#import "../macro/CommonMacros.ftl" as lib>
<@lib.handleExceptions>
    <@lib.sourceLocalVarAssignment/>
    <@lib.nullHandling handling=nullHandling variableType=targetType!"" variableName=targetVariableName!"">
        <#if ext.targetBeanName?has_content>${ext.targetBeanName}.</#if>${ext.targetWriteAccessorName}<@lib.handleWrite><#if nullHandling.valueCheck??>${targetVariableName!sourceReference}<#else><@lib.handleAssignment/></#if></@lib.handleWrite>;
    </@lib.nullHandling>
</@lib.handleExceptions>