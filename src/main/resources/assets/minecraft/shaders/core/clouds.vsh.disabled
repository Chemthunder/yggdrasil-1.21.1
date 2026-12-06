#version 150
#moj_import <fog.glsl>

in vec3 Position;
in vec4 Color;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform int FogShape;
uniform vec3 WorldBoxPosition;
uniform float WorldBoxRadius;

out float vertexDistance;
out vec4 vertexColor;
out float posAlpha;

vec3 boxMax(float radius) {
    float maxX = WorldBoxPosition.x + radius / 2;
    float maxY = WorldBoxPosition.y + radius / 2;
    float maxZ = WorldBoxPosition.z + radius / 2;

    return vec3(maxX, maxY, maxZ);
}

vec3 boxMin(float radius) {
    float minX = WorldBoxPosition.x - radius / 2;
    float minY = WorldBoxPosition.y - radius / 2;
    float minZ = WorldBoxPosition.z - radius / 2;

    return vec3(minX, minY, minZ);
}

float squaredMagnitude(vec3 pos, float radius) {
    vec3 minB = boxMin(radius);
    vec3 maxB = boxMax(radius);

    float d = max(max(minB.x - pos.x, pos.x - maxB.x), 0.0);
    float e = max(max(minB.y - pos.y, pos.y - maxB.y), 0.0);
    float f = max(max(minB.z - pos.z, pos.z - maxB.z), 0.0);
    return d * d + e * e + f * f;
}

float distanceAlpha(vec3 pos, float radius) {
    vec3 minB = boxMin(radius);
    vec3 maxB = boxMax(radius);

    float outside = squaredMagnitude(pos, radius);
    float wallDist = outside > 0 ? sqrt(outside) : min(
            min(pos.x - minB.x, maxB.x - pos.x),
            min(
                    min(pos.y - minB.y, maxB.y - pos.y),
                    min(pos.z - minB.z, maxB.z - pos.z)
            )
    );

    float checkDist = 50.0;
    return clamp((wallDist - checkDist) / checkDist, 0.0, 1.0);
}

// Custom cloud fog algorithm by Balint, for use in Sodium
void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    vec4 pos = ModelViewMat * vec4(Position.x, 0.0, Position.z, 1.0);
    vertexDistance = length(pos.xyz);
    posAlpha = distanceAlpha(WorldBoxPosition, WorldBoxRadius);
    vertexColor = vec4(Color.rgb, Color.a * posAlpha);
}