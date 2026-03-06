package com.msr.smartler.admin.process.beans;

/**
 * class HealthBean.java
 * 
 * @author debajyoti
 * @author $Author: $
 * @version $Revision: $
 * @date Feb 27, 2017
 */

public class HealthBean
{
    private String    status;

    private DiskSpace diskSpace;

    public HealthBean()
    {       
    }
    
    public HealthBean(String string)
    {
        status = "DOWN";
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public DiskSpace getDiskSpace()
    {
        return diskSpace;
    }

    public void setDiskSpace(DiskSpace diskSpace)
    {
        this.diskSpace = diskSpace;
    }

    @Override
    public String toString()
    {
        return "HealthBean [status = " + status + ", diskSpace = " + diskSpace + "]";
    }

    public static class DiskSpace
    {
        private String total;

        private String free;

        private String status;

        private String threshold;

        public String getTotal()
        {
            return total;
        }

        public void setTotal(String total)
        {
            this.total = total;
        }

        public String getFree()
        {
            return free;
        }

        public void setFree(String free)
        {
            this.free = free;
        }

        public String getStatus()
        {
            return status;
        }

        public void setStatus(String status)
        {
            this.status = status;
        }

        public String getThreshold()
        {
            return threshold;
        }

        public void setThreshold(String threshold)
        {
            this.threshold = threshold;
        }

        @Override
        public String toString()
        {
            return "DiskSpace [total = " + total + ", free = " + free + ", status = " + status + ", threshold = "
                    + threshold + "]";
        }
    }
}