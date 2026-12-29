<#--

    Copyright MapStruct Authors.

    Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0

-->
<#-- @ftlvariable name="" type="org.mapstruct.ap.internal.model.common.NegatePresenceCheck" -->
!( <@includeModel object=presenceCheck
               targetPropertyName=ext.targetPropertyName
               sourcePropertyName=ext.sourcePropertyName
               targetType=ext.targetType/> )