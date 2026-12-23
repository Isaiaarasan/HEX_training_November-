package com.utility;

import com.dto.ProposalMatchDto;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;

/**
 * Simple JUnit 5 test (no Mockito) for skill-match ranking logic.
 */
public class ProposalMatchSortUtilityTest {

    @Test
    public void higherSkillMatchRanksFirst() {
        ProposalMatchDto lowMatch = new ProposalMatchDto(1, 10, 101, "Dev A", 300, "PENDING", 1, 3, "Java");
        ProposalMatchDto highMatch = new ProposalMatchDto(2, 10, 102, "Dev B", 500, "PENDING", 3, 3, "Java, SQL, Spring");

        List<ProposalMatchDto> sorted = List.of(lowMatch, highMatch)
                .stream()
                .sorted(new ProposalMatchSortUtility())
                .toList();

        Assertions.assertEquals("Dev B", sorted.get(0).freelancerName());
        Assertions.assertEquals("Dev A", sorted.get(1).freelancerName());
    }

    @Test
    public void equalSkillMatchRanksLowerBidFirst() {
        ProposalMatchDto higherBid = new ProposalMatchDto(1, 10, 101, "Dev A", 600, "PENDING", 2, 3, "Java, SQL");
        ProposalMatchDto lowerBid = new ProposalMatchDto(2, 10, 102, "Dev B", 450, "PENDING", 2, 3, "Java, SQL");

        List<ProposalMatchDto> sorted = List.of(higherBid, lowerBid)
                .stream()
                .sorted(new ProposalMatchSortUtility())
                .toList();

        Assertions.assertEquals("Dev B", sorted.get(0).freelancerName());
        Assertions.assertEquals("Dev A", sorted.get(1).freelancerName());
    }
}
