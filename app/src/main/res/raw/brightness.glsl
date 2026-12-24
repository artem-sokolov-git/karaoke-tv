// Яркость кадра в сером: по ней приложение ищет чёрные поля.
precision mediump float;

uniform sampler2D uTexSampler;
varying vec2 vPosition;

void main() {
    vec3 color = texture2D(uTexSampler, vPosition).rgb;
    gl_FragColor = vec4(vec3(max(color.r, max(color.g, color.b))), 1.0);
}
