package com.hcl.apidoc.books.validation;

public interface CopyCountAware {
    Integer totalCopies();

    Integer availableCopies();
}
