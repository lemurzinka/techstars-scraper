package com.example.demo.dto;

import com.example.demo.domain.entity.Job;
import com.example.demo.domain.entity.Location;
import com.example.demo.domain.entity.Organization;
import com.example.demo.domain.entity.Tag;
import com.example.demo.domain.repository.TagRepository;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public record JobDTO(
        Long id,
        String positionName,
        String laborFunction,
        Long postedAtEpochSec,
        String jobPageUrl,
        String organizationTitle,
        List<String> locations,
        List<String> tags
) {
    public static JobDTO fromEntity(Job job) {
        return new JobDTO(
                job.getId(),
                job.getPositionName(),
                job.getLaborFunction(),
                job.getPostedAtEpochSec(),
                job.getJobPageUrl(),
                job.getOrganization() != null ? job.getOrganization().getTitle() : null,
                job.getLocations().stream().map(Location::getRawText).toList(),
                job.getTags().stream().map(Tag::getName).toList()
        );
    }

    public static JobDTO fromDetails(com.example.demo.scraper.JobDetails d) {
        return new JobDTO(
                null,
                d.positionName(),
                d.laborFunction(),
                d.postedAtEpochSec(),
                d.jobPageUrl(),
                d.orgTitle(),
                d.locations(),
                d.tags()
        );
    }



    public Job toEntity(TagRepository tagRepository) {
        Job job = new Job();
        job.setPositionName(positionName);
        job.setLaborFunction(laborFunction);
        job.setPostedAtEpochSec(postedAtEpochSec);
        job.setJobPageUrl(jobPageUrl);

        if (jobPageUrl == null || jobPageUrl.isBlank()) {
            System.out.println("⚠️ Skipping job with empty jobPageUrl");
            return null;
        }

        if (organizationTitle != null) {
            var org = new Organization();
            org.setTitle(organizationTitle);
            job.setOrganization(org);
        }

        if (locations != null) {
            List<Location> locs = locations.stream().map(loc -> {
                Location l = new Location();
                l.setRawText(loc);
                l.setJob(job);
                return l;
            }).toList();
            job.setLocations(locs);
        }

        if (tags != null) {
            Set<Tag> tagSet = tags.stream().map(tagName -> {
                return tagRepository.findByName(tagName)
                        .orElseGet(() -> {
                            Tag newTag = new Tag();
                            newTag.setName(tagName);
                            return tagRepository.save(newTag);
                        });
            }).collect(Collectors.toSet());
            job.setTags(tagSet);
        }

        return job;
    }

}
