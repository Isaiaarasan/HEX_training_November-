package com.dao;

import com.dao.impl.ClientDaoImpl;
import com.dto.ProposalMatchDto;
import com.exception.InvalidInputException;
import com.repository.ClientRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ClientDaoTest {

    @InjectMocks
    ClientDao clientDao = new ClientDaoImpl();

    @Mock
    ClientRepository clientRepository = new ClientRepository();

    @Test
    public void postJobSuccess() {
        clientDao.postJob(" alice ", " Java API ", " Build REST API ", 1500.0, List.of("Java", "SQL"));
        verify(clientRepository, times(1))
                .postJob("alice", "Java API", "Build REST API", 1500.0, List.of("Java", "SQL"));
    }

    @Test
    public void postJobInvalidInputs() {
        Assertions.assertThrows(InvalidInputException.class,
                () -> clientDao.postJob("alice", "", "Desc", 500, List.of("Java")));
        Assertions.assertThrows(InvalidInputException.class,
                () -> clientDao.postJob("alice", "Title", "Desc", 0, List.of("Java")));
        Assertions.assertThrows(InvalidInputException.class,
                () -> clientDao.postJob("alice", "Title", "Desc", 500, List.of()));
        verifyNoInteractions(clientRepository);
    }

    @Test
    public void getProposalsRankedBySkillMatchSortsDescending() {
        ProposalMatchDto lowMatch = new ProposalMatchDto(1, 10, 101, "Dev A", 400, "PENDING", 1, 3, "Java");
        ProposalMatchDto highMatch = new ProposalMatchDto(2, 10, 102, "Dev B", 500, "PENDING", 3, 3, "Java, SQL, Spring");
        ProposalMatchDto tieLowerBid = new ProposalMatchDto(3, 10, 103, "Dev C", 450, "PENDING", 3, 3, "Java, SQL, Spring");

        when(clientRepository.getProposalsRankedBySkillMatch("alice", 10))
                .thenReturn(List.of(lowMatch, highMatch, tieLowerBid));

        List<ProposalMatchDto> ranked = clientDao.getProposalsRankedBySkillMatch(" alice ", 10);
        Assertions.assertEquals(List.of(tieLowerBid, highMatch, lowMatch), ranked);
    }

    @Test
    public void acceptProposalAndCompleteContractSuccess() {
        clientDao.acceptProposal(" alice ", 5);
        verify(clientRepository, times(1)).acceptProposal("alice", 5);

        clientDao.completeContractAndPay(" alice ", 8, 0.10);
        verify(clientRepository, times(1)).completeContractAndPay("alice", 8, 0.10);
    }

    @Test
    public void recordReviewInvalidRating() {
        Assertions.assertThrows(InvalidInputException.class,
                () -> clientDao.recordReview("alice", 1, 6, "Great"));
        verifyNoInteractions(clientRepository);
    }
}
