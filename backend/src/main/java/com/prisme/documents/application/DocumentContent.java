package com.prisme.documents.application;

import com.prisme.documents.domain.Document;
import java.io.InputStream;

public record DocumentContent(Document document, InputStream content) {}
