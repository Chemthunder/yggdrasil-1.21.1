#version 150

#moj_import <fog.glsl>

in vec3 Position;
in vec2 UV0;
in vec4 Color;
in vec3 Normal;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform int FogShape;
uniform vec3 WorldBoxPosition;

out vec2 texCoord0;
out float vertexDistance;
out vec4 vertexColor;

float squaredMagnitude(vec3 pos) {
    float maxX = WorldBoxPosition.x + radius / 2;
    float maxY = WorldBoxPosition.y + radius / 2;
    float maxZ = WorldBoxPosition.z + radius / 2;

    float minX = WorldBoxPosition.x - radius / 2;
    float minY = WorldBoxPosition.y - radius / 2;
    float minZ = WorldBoxPosition.z - radius / 2;

    float d = max(max(minX - pos.x, pos.x - maxX), 0.0);
    float e = max(max(minY - pos.y, pos.y - maxY), 0.0);
    float f = max(max(minZ - pos.z, pos.z - maxZ), 0.0);
    return d * d + e * e + f * f;
}

// TODO: Add fading and separate alpha getter, as well as increasing radius
bool isLocationInRange(vec3 pos) {
    float radius = 40.0;

    float maxX = WorldBoxPosition.x + radius / 2;
    float maxY = WorldBoxPosition.y + radius / 2;
    float maxZ = WorldBoxPosition.z + radius / 2;

    float minX = WorldBoxPosition.x - radius / 2;
    float minY = WorldBoxPosition.y - radius / 2;
    float minZ = WorldBoxPosition.z - radius / 2;

    float outside = squaredMagnitude(pos);
    float borderDistance = outside > 0 ? sqrt(outside) : min(min(pos.x - minX, maxX - pos.x), min(min(pos.y - minY, maxY - pos.y), min(pos.z - minZ, maxZ - pos.z)));
    alpha = clamp(1.0 - ((borderDistance - 50.0) / 50.0), 0.0, 1.0);
    return alpha > 0.0;
}

void main() {
    vec4 pos = ModelViewMat * vec4(Position, 1.0);
    gl_Position = ProjMat * pos;

    texCoord0 = UV0;
    vertexDistance = fog_distance(pos.xyz, FogShape);
    if (isLocationInRange(pos.xyz)) {
        vertexColor = vec4(Color.rgb, 0.0);
    } else {
        vertexColor = Color;
    }
}
