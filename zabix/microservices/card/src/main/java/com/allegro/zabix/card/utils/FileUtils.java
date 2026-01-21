package com.allegro.zabix.card.utils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import lombok.extern.slf4j.Slf4j;

/**
 * Tools for working with files.
 */
@Slf4j
public class FileUtils
{
    /**
     * Reads file contents.
     * 
     * @param filePath
     *            path to the file
     * @return file contents in a single string
     * @throws IOException
     *             if reading failed
     */
    public static String readFile(Path filePath) throws IOException
    {
        return Files.readString(filePath, StandardCharsets.UTF_8);
    }

    private FileUtils()
    {
    }
}
