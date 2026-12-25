/*
 * Copyright MapStruct Authors.
 *
 * Licensed under the Apache License version 2.0, available at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mapstruct.ap.internal.model.source;

import java.util.IllformedLocaleException;
import java.util.Locale;
import javax.lang.model.element.AnnotationMirror;
import javax.lang.model.element.AnnotationValue;
import javax.lang.model.element.ExecutableElement;

import org.mapstruct.ap.internal.util.FormattingMessager;
import org.mapstruct.ap.internal.util.Message;

/**
 * Checks the {@code locale} of {@code @Mapping}, {@code @IterableMapping} and {@code @MapMapping}.
 * <p>
 * Only the syntax of the language tag is checked, not whether the locale is available: the locales that are available
 * when compiling can differ from the ones that are available when the mapper runs.
 *
 * @author Filip Hrisafov
 */
final class FormattingLocale {

    private FormattingLocale() {
    }

    /**
     * @param locale the locale as given in the annotation, can be {@code null}
     * @param method the mapping method
     * @param mirror the annotation that declares the locale
     * @param annotationValue the value of the locale attribute
     * @param messager the messager to report a whitespace or a malformed language tag with
     *
     * @return the locale without surrounding whitespace, which is empty for the root locale, or {@code null} when no
     * locale is given or when it is not a well-formed language tag, which is reported as an error
     */
    static String resolve(String locale, ExecutableElement method, AnnotationMirror mirror,
                          AnnotationValue annotationValue, FormattingMessager messager) {
        if ( locale == null ) {
            return null;
        }

        String trimmedLocale = locale.trim();
        if ( !trimmedLocale.equals( locale ) ) {
            messager.printMessage(
                method,
                mirror,
                annotationValue,
                Message.GENERAL_LOCALE_WHITESPACE_TRIMMED,
                locale,
                trimmedLocale
            );
        }

        if ( trimmedLocale.isEmpty() || isWellFormed( trimmedLocale ) ) {
            // An explicitly empty locale is kept: Locale#forLanguageTag returns the root locale for it
            return trimmedLocale;
        }

        // A common mistake is to use the format of Locale#toString, e.g. de_CH instead of de-CH
        String suggestion = trimmedLocale.replace( '_', '-' );
        if ( !suggestion.equals( trimmedLocale ) && isWellFormed( suggestion ) ) {
            messager.printMessage(
                method,
                mirror,
                annotationValue,
                Message.GENERAL_INVALID_LOCALE_DID_YOU_MEAN,
                trimmedLocale,
                suggestion
            );
        }
        else {
            messager.printMessage( method, mirror, annotationValue, Message.GENERAL_INVALID_LOCALE, trimmedLocale );
        }

        return null;
    }

    private static boolean isWellFormed(String languageTag) {
        try {
            new Locale.Builder().setLanguageTag( languageTag );
            return true;
        }
        catch ( IllformedLocaleException e ) {
            return false;
        }
    }
}
