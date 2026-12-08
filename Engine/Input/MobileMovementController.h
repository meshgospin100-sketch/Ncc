#pragma once

#include <algorithm>
#include <cmath>

namespace ncc {

struct MobileMovementInput {
    float horizontal = 0.0f;
    float forward = 0.0f;
};

class MobileMovementController {
public:
    explicit MobileMovementController(float moveSpeed = 4.5f)
        : moveSpeed_(moveSpeed > 0.0f ? moveSpeed : 4.5f) {}

    void setInput(float horizontal, float forward) {
        input_.horizontal = clampAxis(horizontal);
        input_.forward = clampAxis(forward);
        const float magnitude = std::sqrt(
            input_.horizontal * input_.horizontal +
            input_.forward * input_.forward);
        if (magnitude > 1.0f) {
            input_.horizontal /= magnitude;
            input_.forward /= magnitude;
        }
    }

    void release() { input_ = {}; }

    bool isMoving() const {
        return input_.horizontal != 0.0f || input_.forward != 0.0f;
    }

    // Camera-relative movement on the XZ plane. Yaw is in radians.
    void getVelocity(float cameraYawRadians, float& outX, float& outZ) const {
        const float sinYaw = std::sin(cameraYawRadians);
        const float cosYaw = std::cos(cameraYawRadians);
        outX = (input_.horizontal * cosYaw -
                input_.forward * sinYaw) * moveSpeed_;
        outZ = (-input_.horizontal * sinYaw -
                input_.forward * cosYaw) * moveSpeed_;
    }

    const MobileMovementInput& input() const { return input_; }
    float moveSpeed() const { return moveSpeed_; }
    void setMoveSpeed(float speed) {
        if (speed > 0.0f) moveSpeed_ = speed;
    }

private:
    static float clampAxis(float value) {
        return std::max(-1.0f, std::min(1.0f, value));
    }

    MobileMovementInput input_{};
    float moveSpeed_;
};

} // namespace ncc
