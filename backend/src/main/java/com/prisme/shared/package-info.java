/**
 * Shared kernel: small, stable building blocks used by every module (money, base exceptions, error handling).
 * It is an open module, but it must stay small and must never depend on another module.
 */
@ApplicationModule(displayName = "Shared Kernel", type = ApplicationModule.Type.OPEN)
package com.prisme.shared;

import org.springframework.modulith.ApplicationModule;
