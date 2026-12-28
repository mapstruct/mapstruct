<#--

    Copyright MapStruct Authors.

    Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0

-->
<#-- @ftlvariable name="" type="org.mapstruct.ap.internal.model.MapKeyMappingConstructorFragment" -->
this.${variableName} = <@includeModel object=creation/>();
<#list mappings as mapping>
this.${variableName}.put( ${mapping.source}, ${mapping.target} );
</#list>
