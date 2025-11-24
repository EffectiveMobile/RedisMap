package org.redis.scan;

import redis.clients.jedis.params.ScanParams;
import redis.clients.jedis.resps.ScanResult;

import java.util.Collections;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.function.Function;

public class ScanIterator<T> implements Iterator<T> {

    private String cursor = ScanParams.SCAN_POINTER_START;

    private Iterator<T> buffer = Collections.emptyIterator();

    private final Function<String, ScanResult<T>> scanner;

    private boolean finished = false;


    public ScanIterator(Function<String, ScanResult<T>> scanner) {
        this.scanner = scanner;
    }

    @Override
    public boolean hasNext() {
        if (finished && !buffer.hasNext()) {
            return false;
        }

        while (!buffer.hasNext() && !finished) {
            ScanResult<T> result = scanner.apply(cursor);
            cursor = result.getCursor();
            buffer = result.getResult().iterator();
            if ("0".equals(cursor)) {
                finished = true;
            }
        }
        return true;
    }

    @Override
    public T next() {
        if (!hasNext()) throw new NoSuchElementException();
        return buffer.next();
    }
}