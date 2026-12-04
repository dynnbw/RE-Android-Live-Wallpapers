#version 300 es
uniform mat4 uMVPMatrix;
in vec3 aPosition;
in vec2 aTexCoord;
out highp vec2 vTexCoord;
void main() {
  gl_Position = uMVPMatrix * vec4(aPosition, 1.0);
  vTexCoord = aTexCoord;
}
