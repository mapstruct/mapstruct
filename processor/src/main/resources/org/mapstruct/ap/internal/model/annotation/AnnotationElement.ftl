<#--

    Copyright MapStruct Authors.

    Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0

-->
<#-- @ftlvariable name="" type="org.mapstruct.ap.internal.model.annotation.AnnotationElement" -->
<#-- No <@compress> here: it would also collapse whitespace inside String values -->
<#if elementName??>${elementName} = </#if><#if (values?size > 1) >{ </#if><#t>
<#list values as value>
    <#if boolean>
        ${value?c}<#t>
    <#elseif byte>
        ${value}<#t>
    <#elseif character>
        '${(value == "'")?then(r"\'", value?j_string)}'<#t>
    <#elseif class>
        <@includeModel object=value raw=true/>.class<#t>
    <#elseif double>
        ${value?c}<#t>
    <#elseif enum>
        <@includeModel object=value/><#t>
    <#elseif float>
        ${value?c}f<#t>
    <#elseif integer>
        ${value?c}<#t>
    <#elseif long>
        ${value?c}L<#t>
    <#elseif short>
        ${value?c}<#t>
    <#elseif string>
        "${value?j_string}"<#t>
    </#if>
    <#if value_has_next>, </#if><#t>
</#list>
<#if (values?size > 1) > }</#if><#t>
