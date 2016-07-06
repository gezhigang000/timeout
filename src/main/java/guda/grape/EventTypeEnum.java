package guda.grape;

/**
 * Created by well on 15/11/10.
 */
public enum EventTypeEnum {

    DEMO1_TIMEOUT("超时事件1"),
    DEMO2_TIMEOUT("超时事件2"),

    ;


    private String desc;


    EventTypeEnum(String desc) {
        this.desc = desc;
    }


    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }
}
