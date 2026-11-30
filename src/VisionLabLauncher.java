package com.parallelvisionlab;

import com.parallelvisionlab.engine.*;
import com.parallelvisionlab.model.*;
import com.parallelvisionlab.service.*;

import java.nio.file.*;
import java.time.Duration;

public final class VisionLabLauncher {

    private VisionLabLauncher() {
    }

    public static void main(String[] args) throws Exception {

        CpuLimits.applyProcessLimit();

    }

}