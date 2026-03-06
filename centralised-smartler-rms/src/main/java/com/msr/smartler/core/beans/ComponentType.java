package com.msr.smartler.core.beans;

public enum ComponentType
{

    LIGHT("LIGHT"), CAMERA("CAMERA"), CURTAIN("DRAPE"), MULTI_OPT("MULTI_OPT"), FAN("CEILING_FAN"), COOLMASTER(
            "AIR_CONDITION"), IRBLASTER("IR_BLASTER"), SCENE("SCENE");

    private String componentType;

    private ComponentType(String componentType)
    {
        this.componentType = componentType;
    }

    public String getComponentType()
    {
        return componentType;
    }

    public static ComponentType getComponentTypeByValue(String value)
    {
        switch (value)
        {
            case "LIGHT":
                return LIGHT;

            case "CAMERA":
                return CAMERA;

            case "DRAPE":
                return CURTAIN;

            case "MULTI_OPT":
                return MULTI_OPT;

            case "CEILING_FAN":
                return FAN;

            case "AIR_CONDITION":
                return COOLMASTER;

            case "IR_BLASTER":
                return IRBLASTER;
            case "SCENE":
                return SCENE;

        }
        return null;
    }
}
