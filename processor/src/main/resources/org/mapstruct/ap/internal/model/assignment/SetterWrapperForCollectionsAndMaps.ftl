<#--

    Copyright MapStruct Authors.

    Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0

-->
<#-- @ftlvariable name="" type="org.mapstruct.ap.internal.model.assignment.SetterWrapperForCollectionsAndMaps" -->
<#import "../macro/CommonMacros.ftl" as lib>
<@lib.sourceLocalVarAssignment/>
<@lib.handleExceptions>
  <#if ext.targetBeanName?has_content>${ext.targetBeanName}.</#if>${ext.targetWriteAccessorName}<@lib.handleWrite><#if directAssignment><@wrapInCollectionInitializer/><#else><@lib.handleAssignment/></#if></@lib.handleWrite>;
</@lib.handleExceptions>
<#--
  wraps the assignment in a collection initializer (new collection, or EnumSet.copyOf)
-->
<#macro wrapInCollectionInitializer><@compress single_line=true>
    <#if enumSet>
      EnumSet.copyOf( <@lib.handleAssignment/> )
    <#else>
      <@includeModel object=newInstance/>( <@lib.handleAssignment/> )
    </#if>
</@compress></#macro>