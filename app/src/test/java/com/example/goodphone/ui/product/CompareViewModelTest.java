package com.example.goodphone.ui.product;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.SavedStateHandle;

import com.example.goodphone.data.api.ApiServerRule;
import com.example.goodphone.data.model.Product;
import com.example.goodphone.data.repo.ProductRepository;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;

import org.junit.Rule;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public class CompareViewModelTest {
    private static final String FIRST =
            "{\"id\":\"p1\",\"specs\":{\"ram\":\"8 GB\",\"network\":\"5G\"}}";
    private static final String SECOND =
            "{\"id\":\"p2\",\"specs\":{\"ram\":\"12 GB\",\"network\":\"5G\"}}";

    @Rule
    public final InstantTaskExecutorRule instant = new InstantTaskExecutorRule();
    @Rule
    public final ApiServerRule backend = new ApiServerRule();
    private final SavedStateHandle args = new SavedStateHandle();

    @Test
    public void readsBothPhonesAndCanHideWhatIsTheSame() throws Exception {
        backend.answer(200, FIRST);
        backend.answer(200, SECOND);
        CompareViewModel compare = open(new ProductRepository(backend.api));
        assertTrue(backend.request().getPath().endsWith("/products/p1"));
        assertTrue(backend.request().getPath().endsWith("/products/p2"));
        assertEquals("p2", compare.comparison().getValue().data.second.id);
        assertEquals(2, compare.rows().getValue().size());

        compare.showOnlyDifferences(true);
        assertEquals("12 GB", compare.rows().getValue().get(0).second);
        assertEquals(1, compare.rows().getValue().size());
        compare.showOnlyDifferences(false);
        assertEquals(2, compare.rows().getValue().size());
    }

    @Test
    public void onePhoneThatIsGoneFailsTheComparisonUntilItIsAskedAgain() {
        backend.answer(200, FIRST);
        backend.answerError(404, AppError.NOT_FOUND);
        CompareViewModel compare = open(new ProductRepository(backend.api));
        assertEquals(AppError.NOT_FOUND, compare.comparison().getValue().error.code);
        compare.showOnlyDifferences(true);
        assertNull(compare.rows().getValue());

        backend.answer(200, FIRST);
        backend.answer(200, SECOND);
        compare.load();
        assertEquals(1, compare.rows().getValue().size());
    }

    @Test
    public void answersToAnEarlierLoadAreIgnored() {
        ProductRepository products = mock(ProductRepository.class);
        List<ResultCallback<Product>> answers = new ArrayList<>();
        doAnswer(call -> answers.add(call.getArgument(1))).when(products).get(anyString(), any());
        CompareViewModel compare = open(products);
        compare.load();

        answers.get(0).onError(new AppError(404, AppError.NOT_FOUND, null));
        answers.get(1).onSuccess(new Product());
        assertTrue(compare.comparison().getValue().isLoading());
        answers.get(3).onSuccess(new Product());
        assertTrue(compare.comparison().getValue().isLoading());
        answers.get(2).onSuccess(new Product());
        assertTrue(compare.rows().getValue().isEmpty());
    }

    private CompareViewModel open(ProductRepository products) {
        args.set(CompareViewModel.ARG_FIRST, "p1");
        args.set(CompareViewModel.ARG_SECOND, "p2");
        return new CompareViewModel(products, args);
    }
}
