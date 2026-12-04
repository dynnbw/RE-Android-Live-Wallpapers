#version 300 es
precision mediump float;
uniform sampler2D uSampler;
uniform vec4 uColor;
in highp vec2 vTexCoord;
out vec4 fragColor;
void main() {
  fragColor = texture(uSampler, vTexCoord) * uColor;
}
