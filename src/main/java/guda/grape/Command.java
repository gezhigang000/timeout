package guda.grape;

/**
 * Created by well on 15/3/17.
 */
public interface Command {

    /**
     * 具体的业务处理接口
     * @param taskEvent
     * @param taskFuture
     */
    public void exec(TaskEvent taskEvent, TaskFuture taskFuture);


    public String getEventType();



}
