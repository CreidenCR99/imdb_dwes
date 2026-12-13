package es.educastur.adriancr37.imdb_dwes.service;

import es.educastur.adriancr37.imdb_dwes.dto.ActorDetail;

public interface ActorService {

    ActorDetail findDetail(Integer id);
}