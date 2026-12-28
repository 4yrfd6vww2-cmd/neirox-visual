#version 120

uniform sampler2D DiffuseSampler;
uniform sampler2D PrevSampler;
varying vec2 texCoord;
uniform float BlendFactor;

void main() {
    vec4 currentFrame = texture2D(DiffuseSampler, texCoord);
    vec4 previousFrame = texture2D(PrevSampler, texCoord);
    gl_FragColor = mix(currentFrame, previousFrame, clamp(BlendFactor, 0.0, 0.9));
    gl_FragColor.a = 1.0;
}
