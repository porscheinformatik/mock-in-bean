package com.porscheinformatik.test.mockinbean;

import org.springframework.core.ResolvableType;
import org.springframework.core.annotation.MergedAnnotation;
import org.springframework.core.annotation.MergedAnnotations;
import org.springframework.core.annotation.MergedAnnotations.SearchStrategy;
import org.springframework.util.Assert;
import org.springframework.util.ReflectionUtils;
import org.springframework.util.StringUtils;

import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Field;
import java.lang.reflect.TypeVariable;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Parses {@link MockInBean} and {@link SpyInBean} annotations from a test class and builds
 * the corresponding {@link Definition} → {@link InBeanDefinition} mapping.
 */
class InBeanDefinitionsParser {

    private final Map<Definition, List<InBeanDefinition>> definitions = new HashMap<>();

    void parse(Class<?> source) {
        ReflectionUtils.doWithFields(source, field -> parseField(field, source));
    }

    private void parseField(Field element, Class<?> source) {
        final MergedAnnotations annotations = MergedAnnotations.from(element, SearchStrategy.SUPERCLASS);
        annotations
            .stream(MockInBean.class)
            .map(MergedAnnotation::synthesize)
            .forEach(annotation -> parseMockInBeanAnnotation(annotation, element, source));
        annotations
            .stream(SpyInBean.class)
            .map(MergedAnnotation::synthesize)
            .forEach(annotation -> parseSpyInBeanAnnotation(annotation, element, source));
    }

    private void parseMockInBeanAnnotation(MockInBean annotation, Field field, Class<?> source) {
        final Set<ResolvableType> typesToMock = getOrDeduceTypes(field, source);
        Assert.state(!typesToMock.isEmpty(), () -> "Unable to deduce type to mock from " + field);
        for (ResolvableType typeToMock : typesToMock) {
            final Definition definition = new MockDefinition(field.getName(), typeToMock);
            final InBeanDefinition inBeanDefinition = new InBeanDefinition(
                annotation.value(),
                StringUtils.hasText(annotation.name()) ? annotation.name() : null
            );
            addDefinition(definition, inBeanDefinition);
        }
    }

    private void parseSpyInBeanAnnotation(SpyInBean annotation, Field field, Class<?> source) {
        final Set<ResolvableType> typesToSpy = getOrDeduceTypes(field, source);
        Assert.state(!typesToSpy.isEmpty(), () -> "Unable to deduce type to spy from " + field);
        for (ResolvableType typeToSpy : typesToSpy) {
            final Definition definition = new SpyDefinition(field.getName(), typeToSpy);
            final InBeanDefinition inBeanDefinition = new InBeanDefinition(
                annotation.value(),
                StringUtils.hasText(annotation.name()) ? annotation.name() : null
            );
            addDefinition(definition, inBeanDefinition);
        }
    }

    private void addDefinition(Definition definition, InBeanDefinition inBeanDefinition) {
        definitions.computeIfAbsent(definition, k -> new LinkedList<>()).add(inBeanDefinition);
    }

    private Set<ResolvableType> getOrDeduceTypes(AnnotatedElement element, Class<?> source) {
        Set<ResolvableType> types = new LinkedHashSet<>();
        if (element instanceof Field field) {
            types.add(
                (field.getGenericType() instanceof TypeVariable)
                    ? ResolvableType.forField(field, source)
                    : ResolvableType.forField(field)
            );
        }
        return types;
    }

    Map<Definition, List<InBeanDefinition>> getDefinitions() {
        return Collections.unmodifiableMap(definitions);
    }

}
