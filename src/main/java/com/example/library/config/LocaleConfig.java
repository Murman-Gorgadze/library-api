package com.example.library.config;

import com.example.library.i18n.RequestLocaleResolver;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.QueryParameter;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;

import java.util.List;
import java.util.Locale;

@Configuration
public class LocaleConfig {

    private final Locale defaultLocale;
    private final List<Locale> supportedLocales;

    public LocaleConfig(@Value("${app.i18n.default-locale}") Locale defaultLocale,
                        @Value("${app.i18n.supported-locales}") List<Locale> supportedLocales) {
        this.defaultLocale = defaultLocale;
        this.supportedLocales = supportedLocales;
    }

    @Bean
    public LocaleResolver localeResolver() {
        return new RequestLocaleResolver(defaultLocale, supportedLocales);
    }

    /** Adds the optional "lang" parameter to every endpoint in Swagger UI. */
    @Bean
    public OperationCustomizer langParameterCustomizer() {
        return (operation, handlerMethod) -> {
            StringSchema schema = new StringSchema();
            supportedLocales.forEach(locale -> schema.addEnumItem(locale.getLanguage()));
            return operation.addParametersItem(new QueryParameter()
                    .name(RequestLocaleResolver.LANG_PARAMETER)
                    .description("Response language (default: " + defaultLocale.getLanguage() + ")")
                    .required(false)
                    .schema(schema));
        };
    }
}
