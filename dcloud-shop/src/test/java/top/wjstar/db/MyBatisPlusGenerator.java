package top.wjstar.db;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.generator.AutoGenerator;
import com.baomidou.mybatisplus.generator.config.DataSourceConfig;
import com.baomidou.mybatisplus.generator.config.GlobalConfig;
import com.baomidou.mybatisplus.generator.config.PackageConfig;
import com.baomidou.mybatisplus.generator.config.StrategyConfig;
import com.baomidou.mybatisplus.generator.config.rules.DateType;
import com.baomidou.mybatisplus.generator.config.rules.NamingStrategy;

/**
 * @author wxvirus
 */
public class MyBatisPlusGenerator {
    public static void main(String[] args) {
        GlobalConfig config = new GlobalConfig();
        // 是否支持 AR 模式
        config.setActiveRecord(true)
                .setAuthor("wxvirus")
                .setOutputDir("/Volumes/MOVESPEED/link-generate/demo/src/main/java")
                .setFileOverride(true)
                .setIdType(IdType.AUTO)
                .setDateType(DateType.ONLY_DATE)
                .setServiceName("%sService")
                .setEntityName("%sDO")
                .setBaseResultMap(true)
                .setActiveRecord(false)
                .setBaseColumnList(true);

        DataSourceConfig dsConfig = new DataSourceConfig();
        // 设置数据库类型
        dsConfig.setDbType(DbType.MYSQL)
                .setDriverName("com.mysql.cj.jdbc.Driver")
                .setUrl("jdbc:mysql://127.0.0.1:33306/dcloud_account?useSSL=false&useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai")
                .setUsername("root")
                .setPassword(System.getenv("MYSQL_ROOT_PASSWORD"));

        // 策略配置
        StrategyConfig stConfig = new StrategyConfig();
        // 全局大写命名
        stConfig.setCapitalMode(true)
                .setNaming(NamingStrategy.underline_to_camel)
                .setEntityLombokModel(true)
                .setRestControllerStyle(true)
                .setInclude("account", "traffic", "traffic_task");

        PackageConfig pkConfig = new PackageConfig();
        pkConfig.setParent("top.wjstar")
                .setMapper("mapper")
                .setService("service")
                .setController("controller")
                .setEntity("model")
                .setXml("mapper");

        AutoGenerator ag = new AutoGenerator();
        ag.setGlobalConfig(config)
                .setDataSource(dsConfig)
                .setPackageInfo(pkConfig)
                .setStrategy(stConfig);

        // 执行操作
        ag.execute();
        System.out.println("============ 代码生成完成 ===============");
    }
}
