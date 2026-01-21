package com.allegro.zabix.frog.data;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Stream;
import java.sql.Timestamp;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.allegro.zabix.frog.exceptions.ForbiddenException;
import com.allegro.zabix.frog.exceptions.ResourceNotFoundException;
import com.allegro.zabix.frog.exceptions.ServiceUnavailableException;
import com.allegro.zabix.frog.utils.ConfigProperties;
import org.springframework.web.multipart.MultipartFile;

import java.util.Date;


import lombok.extern.slf4j.Slf4j;

import com.allegro.zabix.frog.utils.AppUserRemoteService;

/**
 * Business logic for users.
 */
@Service
@Slf4j
public class VoteService
{
    private VoteRepository voteRepository;
    private AppUserRemoteService appUserRemoteService;
    private final int pageSize;

    public VoteService(
            VoteRepository voteRepository, ConfigProperties configProperties, AppUserRemoteService appUserRemoteService
    )
    {
        this.voteRepository = voteRepository;
        this.appUserRemoteService = appUserRemoteService;
        this.pageSize = configProperties.pageSize();
    }


    public Vote getVoteById(int voteId)
    {
        Optional<Vote> vote = voteRepository.findById(voteId);

        if (!vote.isPresent())
        {
            throw new ResourceNotFoundException("Frog with given ID doesn't exist.");
        }

        return vote.get();
    }

    public Vote castVote(Integer userId, Integer frogId)
    {

        if (frogId == null)
        {
            throw new ForbiddenException("Frog Id cannot be empty");
        }

        Date date = new Date();
        Vote newVote = new Vote(null, userId, frogId, new Timestamp(date.getTime()));

        newVote = voteRepository.save(newVote);
        return newVote;
    }
}
