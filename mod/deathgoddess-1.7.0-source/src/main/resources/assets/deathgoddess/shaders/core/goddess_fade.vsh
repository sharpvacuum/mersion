#version 150

#moj_import <light.glsl>
#moj_import <fog.glsl>

// The entity shader with one thing added: how high above a given line each vertex is, so that the
// fragment shader can let her fade out below it. Used for the giant of the Punishment of the Five,
// who has no lower half, and wherever she comes apart or together from one end to the other.

in vec3 Position;
in vec4 Color;
in vec2 UV0;
in ivec2 UV1;
in ivec2 UV2;
in vec3 Normal;

uniform sampler2D Sampler1;
uniform sampler2D Sampler2;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform mat3 IViewRotMat;
uniform int FogShape;

uniform vec3 Light0_Direction;
uniform vec3 Light1_Direction;

uniform float FadeY;
uniform float Emissive;

out float vertexDistance;
out vec4 vertexColor;
out vec4 lightMapColor;
out vec4 overlayColor;
out vec2 texCoord0;
out float height;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);

    // Turned back out of the camera's frame: blocks east, up and south of the camera.
    vec3 world = IViewRotMat * Position;
    vertexDistance = fog_distance(ModelViewMat, world, FogShape);
    vertexColor = mix(minecraft_mix_light(Light0_Direction, Light1_Direction, Normal, Color), Color, Emissive);
    lightMapColor = mix(texelFetch(Sampler2, UV2 / 16, 0), vec4(1.0), Emissive);
    overlayColor = texelFetch(Sampler1, UV1, 0);
    texCoord0 = UV0;
    height = world.y - FadeY;
}
