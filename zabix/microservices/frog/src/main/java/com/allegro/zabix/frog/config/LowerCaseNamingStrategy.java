package com.allegro.zabix.frog.config;

import org.springframework.data.relational.core.mapping.NamingStrategy;
import org.springframework.data.relational.core.mapping.RelationalPersistentProperty;
import org.springframework.util.Assert;

/**
 * Changes all class/field names to lowercase to match database's lowercase
 * naming strategy.
 */
public class LowerCaseNamingStrategy implements NamingStrategy
{
    @Override
    public String getColumnName(RelationalPersistentProperty property)
    {
        Assert.notNull(property, "Property must not be null");
        return property.getName().toLowerCase();
    }

    @Override
    public String getTableName(Class<?> type)
    {
        Assert.notNull(type, "Type must not be null");
        return type.getSimpleName().toLowerCase();
    }

}
