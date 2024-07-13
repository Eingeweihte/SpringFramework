package org.example.parsing;

/**
 * @param <I> input data type
 * @param <R> returned result type
 */
public interface ParseService<I, R>
{
    /**
     * @throws ParseException
     *         if some problem was occurred
     */
    R parse(I parseData) throws ParseException;
}
