package com.wizardon007.refinedsfp.util;

import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.resource.Resource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import java.util.function.IntPredicate;

public class SidedResourceHandler<T extends Resource> implements ResourceHandler<T> {
    private final ResourceHandler<T> delegate;
    private final SideMode mode;
    private final IntPredicate canInsertSlot;
    private final IntPredicate canExtractSlot;

    public SidedResourceHandler(ResourceHandler<T> delegate, SideMode mode, IntPredicate canInsertSlot, IntPredicate canExtractSlot) {
        this.delegate = delegate;
        this.mode = mode;
        this.canInsertSlot = canInsertSlot;
        this.canExtractSlot = canExtractSlot;
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public T getResource(int index) {
        return delegate.getResource(index);
    }

    @Override
    public long getAmountAsLong(int index) {
        return delegate.getAmountAsLong(index);
    }

    @Override
    public long getCapacityAsLong(int index, T resource) {
        return delegate.getCapacityAsLong(index, resource);
    }

    @Override
    public boolean isValid(int index, T resource) {
        return mode.allowsInput() && canInsertSlot.test(index) && delegate.isValid(index, resource);
    }

    @Override
    public int insert(int index, T resource, int amount, TransactionContext transaction) {
        if (!mode.allowsInput() || !canInsertSlot.test(index)) return 0;
        return delegate.insert(index, resource, amount, transaction);
    }

    @Override
    public int extract(int index, T resource, int amount, TransactionContext transaction) {
        if (!mode.allowsOutput() || !canExtractSlot.test(index)) return 0;
        return delegate.extract(index, resource, amount, transaction);
    }
}
