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

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;

/**
 * MyBatis-Plus 代码生成器统一入口。
 *
 * <p>所有模块共用这一份代码，差异全部放在 {@code src/main/resources/generator/<name>.properties}：
 * 新增一个业务模块只需要复制一份配置并改 {@code jdbc.url / outputDir / tables}。</p>
 *
 * <p>使用方式：运行本类的 main 方法，参数填配置名（account / link / shop），
 * 或用 {@code -Dgenerator.config=account} 指定。数据库密码只从环境变量
 * {@value #PASSWORD_ENV} 读取。</p>
 *
 * @author wxvirus
 */
public class MyBatisPlusGenerator {

    private static final String CONFIG_DIR = "generator";
    private static final String CONFIG_SUFFIX = ".properties";
    private static final String CONFIG_PROPERTY = "generator.config";
    private static final String PASSWORD_ENV = "MYSQL_ROOT_PASSWORD";
    private static final List<String> FALLBACK_CONFIGS = Arrays.asList("account", "link", "shop");
    /** 配置名只允许字母、数字、下划线、中划线，避免拼成路径穿越 */
    private static final Pattern CONFIG_NAME_PATTERN = Pattern.compile("[A-Za-z0-9_-]+");
    /** outputDir 向上检查 pom.xml 的层数 */
    private static final int OUTPUT_DIR_MAX_ASCEND = 6;

    public static void main(String[] args) {
        try {
            run(args);
        } catch (ConfigException e) {
            System.err.println("[代码生成失败] " + e.getMessage());
            System.exit(1);
        }
        System.out.println("============ 代码生成完成 ===============");
    }

    private static void run(String[] args) {
        String name = resolveConfigName(args);
        Map<String, String> config = loadConfig(name);

        String url = required(config, "jdbc.url");
        String username = required(config, "jdbc.username");
        String outputDir = required(config, "outputDir");
        verifyOutputDir(outputDir);
        String parentPackage = required(config, "parentPackage");
        String author = config.getOrDefault("author", "wxvirus");
        String[] tables = resolveTables(config, name);

        String password = System.getenv(PASSWORD_ENV);
        if (isBlank(password)) {
            throw new ConfigException("环境变量 " + PASSWORD_ENV + " 未设置，无法连接数据库。"
                    + "\n请先设置该变量（例如 IDEA 的 Run Configuration -> Environment variables，"
                    + "或命令行 export " + PASSWORD_ENV + "=xxx），密码与项目根 .env 保持一致。");
        }

        System.out.println("[生成器] 配置: " + name);
        System.out.println("[生成器] 数据库: " + url);
        System.out.println("[生成器] 输出目录: " + outputDir);
        System.out.println("[生成器] 目标表: " + String.join(", ", tables));

        GlobalConfig globalConfig = new GlobalConfig();
        globalConfig.setAuthor(author)
                .setOutputDir(outputDir)
                .setFileOverride(true)
                .setIdType(IdType.AUTO)
                .setDateType(DateType.ONLY_DATE)
                .setServiceName("%sService")
                .setEntityName("%sDO")
                .setBaseResultMap(true)
                .setActiveRecord(false)
                .setBaseColumnList(true);

        DataSourceConfig dataSourceConfig = new DataSourceConfig();
        dataSourceConfig.setDbType(DbType.MYSQL)
                .setDriverName("com.mysql.cj.jdbc.Driver")
                .setUrl(url)
                .setUsername(username)
                .setPassword(password);

        StrategyConfig strategyConfig = new StrategyConfig();
        strategyConfig.setCapitalMode(true)
                .setNaming(NamingStrategy.underline_to_camel)
                .setEntityLombokModel(true)
                .setRestControllerStyle(true)
                .setInclude(tables);

        PackageConfig packageConfig = new PackageConfig();
        packageConfig.setParent(parentPackage)
                .setMapper("mapper")
                .setService("service")
                .setController("controller")
                .setEntity("model")
                .setXml("mapper");

        AutoGenerator generator = new AutoGenerator();
        generator.setGlobalConfig(globalConfig)
                .setDataSource(dataSourceConfig)
                .setPackageInfo(packageConfig)
                .setStrategy(strategyConfig);
        generator.execute();
    }

    /**
     * 配置名优先级：args[0] > -Dgenerator.config=xxx；缺省或非法时列出可用配置。
     */
    private static String resolveConfigName(String[] args) {
        List<String> available = availableConfigs();
        String name = args != null && args.length > 0 && args[0] != null ? args[0].trim() : "";
        if (name.isEmpty()) {
            name = System.getProperty(CONFIG_PROPERTY, "").trim();
        }
        if (name.isEmpty()) {
            throw new ConfigException("未指定配置名。\n用法: 运行 main 时把参数设为模块名（-D" + CONFIG_PROPERTY
                    + "=<name> 亦可）。\n可用配置: " + String.join(", ", available));
        }
        if (name.endsWith(CONFIG_SUFFIX)) {
            name = name.substring(0, name.length() - CONFIG_SUFFIX.length());
        }
        if (!CONFIG_NAME_PATTERN.matcher(name).matches()) {
            throw new ConfigException("配置名 " + name + " 不合法，只允许字母、数字、下划线和中划线。\n可用配置: "
                    + String.join(", ", available));
        }
        if (!available.contains(name) && !configResourceExists(name)) {
            throw new ConfigException("配置 " + name + " 不存在。\n可用配置: " + String.join(", ", available));
        }
        return name;
    }

    /**
     * jar 内无法扫描目录，这里直接看资源能否取到，保证自定义配置名在 jar 中同样可用。
     */
    private static boolean configResourceExists(String name) {
        return classLoader().getResource(CONFIG_DIR + "/" + name + CONFIG_SUFFIX) != null;
    }

    private static Map<String, String> loadConfig(String name) {
        String resource = CONFIG_DIR + "/" + name + CONFIG_SUFFIX;
        Properties properties = new Properties();
        try (InputStream in = classLoader().getResourceAsStream(resource)) {
            if (in == null) {
                throw new ConfigException("类路径下找不到配置文件 " + resource);
            }
            properties.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new ConfigException("读取配置文件 " + resource + " 失败: " + e.getMessage());
        }
        Map<String, String> config = new LinkedHashMap<>();
        for (String key : properties.stringPropertyNames()) {
            config.put(key, properties.getProperty(key).trim());
        }
        return config;
    }

    private static String[] resolveTables(Map<String, String> config, String name) {
        String raw = config.getOrDefault("tables", "");
        List<String> tables = new ArrayList<>();
        for (String table : raw.split(",")) {
            String trimmed = table.trim();
            if (!trimmed.isEmpty()) {
                tables.add(trimmed);
            }
        }
        if (tables.isEmpty()) {
            throw new ConfigException("配置项 tables 为空：请先在 " + CONFIG_DIR + "/" + name + CONFIG_SUFFIX
                    + " 里填写要生成的表名（英文逗号分隔）。为避免误生成整库表，此处不做兜底。");
        }
        return tables.toArray(new String[0]);
    }

    /**
     * 防止 setFileOverride(true) 静默覆盖手写代码：outputDir 及其若干级祖先中存在 pom.xml
     * 时视为指向了 Maven 模块目录，直接拒绝。
     */
    private static void verifyOutputDir(String outputDir) {
        Path dir = Paths.get(outputDir);
        if (!dir.isAbsolute()) {
            throw new ConfigException("配置项 outputDir 必须是绝对路径，当前为 " + outputDir);
        }
        Path current = dir;
        for (int level = 0; level <= OUTPUT_DIR_MAX_ASCEND && current != null; level++) {
            if (Files.exists(current.resolve("pom.xml"))) {
                throw new ConfigException("outputDir 指向了 Maven 模块目录（" + current + "），生成会静默覆盖手写代码。"
                        + "\n请改到仓库外的临时目录（例如 /Volumes/MOVESPEED/link-generate/<module>/src/main/java）。");
            }
            current = current.getParent();
        }
    }

    private static String required(Map<String, String> config, String key) {
        String value = config.get(key);
        if (isBlank(value)) {
            throw new ConfigException("配置项 " + key + " 不能为空");
        }
        return value;
    }

    /**
     * 扫描 classpath 下的 generator 目录列出可用配置；从 jar 运行时退化为固定清单。
     */
    private static List<String> availableConfigs() {
        // 多个 classpath 目录可能各带一份 generator/，用 TreeSet 去重并保持稳定顺序
        Set<String> names = new TreeSet<>();
        try {
            Enumeration<URL> urls = classLoader().getResources(CONFIG_DIR);
            while (urls.hasMoreElements()) {
                URL url = urls.nextElement();
                if (!"file".equals(url.getProtocol())) {
                    continue;
                }
                Path dir = Paths.get(url.toURI());
                try (java.util.stream.Stream<Path> files = Files.list(dir)) {
                    files.map(file -> file.getFileName().toString())
                            .filter(fileName -> fileName.endsWith(CONFIG_SUFFIX))
                            .map(fileName -> fileName.substring(0, fileName.length() - CONFIG_SUFFIX.length()))
                            .sorted()
                            .forEach(names::add);
                }
            }
        } catch (Exception ignored) {
            // 扫描失败时用固定清单兜底，保证能力不变
        }
        return names.isEmpty() ? FALLBACK_CONFIGS : new ArrayList<>(names);
    }

    private static ClassLoader classLoader() {
        ClassLoader loader = Thread.currentThread().getContextClassLoader();
        return loader != null ? loader : MyBatisPlusGenerator.class.getClassLoader();
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private static class ConfigException extends RuntimeException {
        ConfigException(String message) {
            super(message);
        }
    }
}
