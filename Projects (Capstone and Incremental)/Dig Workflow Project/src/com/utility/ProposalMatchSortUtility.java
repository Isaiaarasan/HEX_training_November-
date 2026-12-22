package com.utility;

import com.dto.ProposalMatchDto;

import java.util.Comparator;

/**
 * Ranks freelancer proposals by skill match count (DESC) and proposed amount (ASC).
 */
public class ProposalMatchSortUtility implements Comparator<ProposalMatchDto> {
    @Override
    public int compare(ProposalMatchDto p1, ProposalMatchDto p2) {
        int skillCompare = Integer.compare(p2.matchedSkills(), p1.matchedSkills());
        if (skillCompare != 0) {
            return skillCompare;
        }
        return Double.compare(p1.proposedAmount(), p2.proposedAmount());
    }
}
