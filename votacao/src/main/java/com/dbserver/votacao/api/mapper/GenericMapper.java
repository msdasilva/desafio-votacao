package com.dbserver.votacao.api.mapper;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;

@Component
public class GenericMapper {

    private final ObjectMapper objectMapper;

    public GenericMapper(@Autowired(required = false) ObjectMapper objectMapper) {
        this.objectMapper = (objectMapper != null) ? objectMapper : new ObjectMapper();
    }

    public <D, T> D map(T entity, Class<D> outClass) {
        return objectMapper.convertValue(entity, outClass);
    }

    public <D, T> List<D> mapList(Collection<T> entityList, Class<D> outClass) {
        return entityList.stream()
                .map(entity -> map(entity, outClass))
                .toList();
    }
}
