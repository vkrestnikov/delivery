package microarch.delivery.adapters.in.jobs;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import microarch.delivery.core.application.commands.AssignOrderCommand;
import microarch.delivery.core.application.commands.AssignOrderCommandHandler;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class AssignOrderJob {
    private final AssignOrderCommandHandler assignOrderCommandHandler;

    @Scheduled(fixedRate = 1000)
    public void run() {
        var command = AssignOrderCommand.create().getValue();
        var result = assignOrderCommandHandler.handle(command);
        if (result.isFailure()) {
            log.debug("Failed to assign order: {}", result.getError());
        }
    }
}
