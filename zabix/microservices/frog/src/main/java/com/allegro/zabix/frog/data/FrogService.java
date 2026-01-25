package com.allegro.zabix.frog.data;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Stream;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.allegro.zabix.frog.exceptions.ForbiddenException;
import com.allegro.zabix.frog.exceptions.ResourceNotFoundException;
import com.allegro.zabix.frog.exceptions.ServiceUnavailableException;
import com.allegro.zabix.frog.exceptions.BadInputException;
import com.allegro.zabix.frog.utils.ConfigProperties;
import org.springframework.web.multipart.MultipartFile;


import lombok.extern.slf4j.Slf4j;

import com.allegro.zabix.frog.utils.AppUserRemoteService;

/**
 * Business logic for users.
 */
@Service
@Slf4j
public class FrogService
{
    private FrogRepository frogRepository;
    private AppUserRemoteService appUserRemoteService;
    private Random randomGenerator;
    private final int pageSize;
    private final String bucketUrl;
    private final String frogImageDirectory;

    public FrogService(
            FrogRepository frogRepository, ConfigProperties configProperties, AppUserRemoteService appUserRemoteService
    )
    {
        this.frogRepository = frogRepository;
        this.appUserRemoteService = appUserRemoteService;
        this.pageSize = configProperties.pageSize();
        this.bucketUrl = configProperties.googleBucketUrl();
        this.frogImageDirectory = configProperties.frogImageBucketDirectory();
    }

    /**
     * Gets a frog with given ID.
     *
     * @param frogId
     *            id of a frog to get
     * @return frog with given ID
     */
    public Frog getFrogById(int frogId)
    {
        Optional<Frog> frog = frogRepository.findById(frogId);

        if (!frog.isPresent())
        {
            throw new ResourceNotFoundException("Frog with given ID doesn't exist.");
        }

        return frog.get();
    }

    public Frog createFrog(Integer userId, String name, MultipartFile frog_file)
    {
        if (name == null || name.isBlank())
        {
            throw new ForbiddenException("Frog name cannot be blank");
        }

        if (frog_file == null)
        {
            throw new ForbiddenException("Frog file cannot be empty");
        }

        Frog newFrog = new Frog(null, userId, name, "temporary");
        newFrog = frogRepository.save(newFrog);
        String imageName = "image-frog-" + newFrog.getId() + ".jpg";
        String imageUrl = bucketUrl + "/" + imageName;

        try {
            Path filepath = Paths.get(frogImageDirectory, imageName);
            frog_file.transferTo(filepath);
        }
        catch (IOException e)
        {
            frogRepository.delete(newFrog);
            throw new RuntimeException("Couldn't upload frog image");
        }
        
        newFrog.setImageURL(imageUrl);
        newFrog = frogRepository.save(newFrog);
        return newFrog;
    }

    /**
     * Deletes a frog.
     *
     * @param frogId
     *            id of the frog to delete
     * @return id of the deleted frog
     */
    public int removeFrog(int frogId)
    {
        Frog frog = getFrogById(frogId);
        frogRepository.delete(frog);
        return frogId;
    }

    public List<Frog> getFrogs(int page, Integer frogId, Integer userId, String frogName)
    {
        Pageable pageable = PageRequest.of(page, pageSize, Sort.by("id"));
        if (frogName == null)
        {
            frogName = new String("%");
        }
        return frogRepository.findByFrogIdAndUserIdAndFrogName(frogId, userId, frogName, pageable.getPageSize(), pageable.getOffset());
    }

    public Integer getMaxFrogId()
    {
        return frogRepository.getMaxFrogId();
    }
}
