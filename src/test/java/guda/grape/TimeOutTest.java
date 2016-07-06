package guda.grape;

import java.util.Date;

/**
 * Created by well on 16/7/6.
 */
public class TimeOutTest {

    public static void main(String[] args) {

        TaskEvent taskEvent = new TaskEvent();
        taskEvent.setBizId("1");
        taskEvent.setEventId(1l);
        taskEvent.setEventType(EventTypeEnum.DEMO1_TIMEOUT.name());
        taskEvent.setExecuteTime( new Date().getTime() + 3000);



        TaskEvent taskEvent2 = new TaskEvent();
        taskEvent2.setBizId("2");
        taskEvent2.setEventId(2l);
        taskEvent2.setEventType(EventTypeEnum.DEMO2_TIMEOUT.name());
        taskEvent2.setExecuteTime( new Date().getTime() + 5000);


        TaskEvent taskEvent3 = new TaskEvent();
        taskEvent3.setBizId("3");
        taskEvent3.setEventId(3l);
        taskEvent3.setEventType(EventTypeEnum.DEMO1_TIMEOUT.name());
        taskEvent3.setExecuteTime( new Date().getTime() + 6000);


        TimeoutService timeoutService = new TimeoutService();
        timeoutService.register(taskEvent3);
        timeoutService.register(taskEvent2);
        timeoutService.register(taskEvent);

        timeoutService.unRegister(taskEvent2);

        try {
            Thread.sleep(20*1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }


    }
}
