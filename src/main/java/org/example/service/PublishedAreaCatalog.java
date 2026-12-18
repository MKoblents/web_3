package org.example.service;

import org.example.dto.AreaVersionDto;

import java.util.List;

@FunctionalInterface
public interface PublishedAreaCatalog {

    List<AreaVersionDto> getPublishedAreas();
}
