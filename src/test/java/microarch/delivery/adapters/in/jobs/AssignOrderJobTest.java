package microarch.delivery.adapters.in.jobs;

import libs.errs.Error;
import libs.errs.UnitResult;
import microarch.delivery.core.application.commands.AssignOrderCommand;
import microarch.delivery.core.application.commands.AssignOrderCommandHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.scheduling.annotation.Scheduled;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class AssignOrderJobTest {

    private AssignOrderCommandHandler assignOrderCommandHandler;
    private AssignOrderJob job;

    @BeforeEach
    void setUp() {
        assignOrderCommandHandler = mock(AssignOrderCommandHandler.class);
        job = new AssignOrderJob(assignOrderCommandHandler);
    }

    @Test
    void Test_run_ShouldBeScheduledEverySecond() throws NoSuchMethodException {
        // act
        var schedule = AssignOrderJob.class.getMethod("run").getAnnotation(Scheduled.class);

        // assert
        assertThat(schedule).isNotNull();
        assertThat(schedule.timeUnit().toMillis(schedule.fixedRate())).isEqualTo(1000L);
    }

    @Test
    void Test_run_ShouldCallAssignOrderUseCase() {
        // arrange
        when(assignOrderCommandHandler.handle(any(AssignOrderCommand.class))).thenReturn(UnitResult.success());

        // act
        job.run();

        // assert
        verify(assignOrderCommandHandler, times(1)).handle(any(AssignOrderCommand.class));
    }

    @Test
    void Test_run_CommandHandlerFailure_ShouldNotPreventNextRun() {
        // arrange
        when(assignOrderCommandHandler.handle(any(AssignOrderCommand.class)))
                .thenReturn(UnitResult.failure(Error.of("courier-not-found", "No courier available")))
                .thenReturn(UnitResult.success());

        // act
        job.run();
        job.run();

        // assert
        verify(assignOrderCommandHandler, times(2)).handle(any(AssignOrderCommand.class));
    }
}
