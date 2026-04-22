package com.johnai.domain.port;

import com.johnai.domain.model.RagChunk;
import com.johnai.domain.model.RagQuery;

import java.util.List;

public interface RagSearchPort {

  List<RagChunk> search(RagQuery query);
}
