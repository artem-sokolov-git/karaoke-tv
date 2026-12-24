attribute vec4 aFramePosition;
varying vec2 vPosition;

void main() {
    gl_Position = aFramePosition;
    vPosition = aFramePosition.xy * 0.5 + 0.5;
}
