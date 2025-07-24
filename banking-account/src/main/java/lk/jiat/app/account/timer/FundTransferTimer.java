package lk.jiat.app.account.timer;

import java.io.Serializable;

public class FundTransferTimer implements Serializable {
    private final String taskId;
    private final String taskName;
    private final String baseUserNic;

    public FundTransferTimer(String taskId, String taskName, String baseUserNic){
        this.taskId = taskId;
        this.taskName = taskName;
        this.baseUserNic = baseUserNic;
    }

    public String getTaskId() {
        return taskId;
    }

    public String getTaskName() {
        return taskName;
    }

    public String getBaseUserNic() {
        return baseUserNic;
    }
}
