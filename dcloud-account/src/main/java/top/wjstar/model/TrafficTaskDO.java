package top.wjstar.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 流量包任务表
 * </p>
 *
 * @author wxvirus
 * @since 2026-12-09
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("traffic_task")
public class TrafficTaskDO implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 账号
     */
    private Long accountNo;

    /**
     * 流量包 id
     */
    private Long trafficId;

    /**
     * 使用次数
     */
    private Integer useTimes;

    /**
     * 锁定状态 LOCK,完成 FINISH,取消 CANCEL
     */
    private String lockState;

    /**
     * 唯一标识
     */
    private String messageId;

    private Date gmtCreate;

    private Date gmtModified;


}
