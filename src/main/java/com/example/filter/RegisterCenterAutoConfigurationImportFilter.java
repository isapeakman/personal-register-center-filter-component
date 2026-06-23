package com.example.filter;

import com.example.bean.EurekaAutoConfigurationBean;
import com.example.bean.NacosAutoConfigurationBean;
import io.micrometer.common.util.StringUtils;
import org.springframework.boot.autoconfigure.AutoConfigurationImportFilter;
import org.springframework.boot.autoconfigure.AutoConfigurationMetadata;
import org.springframework.context.EnvironmentAware;
import org.springframework.core.env.Environment;

import java.util.Map;
import java.util.Optional;

public class RegisterCenterAutoConfigurationImportFilter implements AutoConfigurationImportFilter, EnvironmentAware {

    private Environment environment;

    private static final String NACOS = "nacos";

    private static final String EUREKA = "eureka";

    private static final Map<String,String> eurekaAutoConfigurationBeanNameMap = EurekaAutoConfigurationBean.autoConfigurationBeanNameMap();

    private static final Map<String,String> nacosAutoConfigurationBeanNameMap = NacosAutoConfigurationBean.autoConfigurationBeanNameMap();


    @Override
    public boolean[] match(final String[] autoConfigurationClasses, final AutoConfigurationMetadata autoConfigurationMetadata) {
        //从配置中读取service.register.type的配置，如果读取不到则默认使用nacos
        String type = Optional.ofNullable(environment.getProperty("service.register.type")).filter(StringUtils::isNotEmpty).orElse(NACOS);

        boolean[] match = new boolean[autoConfigurationClasses.length];
        //如果是nacos则将eureka相关的装配bean进行排除
        if (NACOS.equals(type)) {
            for (int i = 0; i < autoConfigurationClasses.length; i++) {
                match[i] = eurekaAutoConfigurationBeanNameMap.get(autoConfigurationClasses[i]) == null;
            }
            //如果是eureka则将eureka相关的装配bean进行排除
        }else if (EUREKA.equals(type)) {
            for (int i = 0; i < autoConfigurationClasses.length; i++) {
                match[i] = nacosAutoConfigurationBeanNameMap.get(autoConfigurationClasses[i]) == null;
            }
        }else {
            for (int i = 0; i < autoConfigurationClasses.length; i++) {
                match[i] = true;
            }
        }
        return match;
    }
    /**
     * 设置environment，用来读取配置
     * */
    @Override
    public void setEnvironment(final Environment environment) {
        this.environment = environment;
    }
}
