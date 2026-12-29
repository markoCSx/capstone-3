package org.yearup.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.jdbc.Sql;
import org.yearup.models.CartItem;

import static org.junit.jupiter.api.Assertions.*;


@DataJpaTest
@Sql(scripts = "classpath:test-insert-data.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class ShoppingCartRepositoryTest {

    @Autowired
    ShoppingCartRepository shoppingCartRepository;

    @Test
    void findByUserIdAndProductId_should_return_null_for_non_existent_item() {
        CartItem actual = this.shoppingCartRepository.findByUserIdAndProductId(1,2);
        assertNull(actual);
    }
}