// Кассета VHS: размытый съехавший цвет, дрожание строк, шум и ползущая полоса помех.
precision highp float;

uniform sampler2D uTexSampler;
uniform float uTime;
varying vec2 vPosition;

const float LINES = 240.0;
const vec3 LUMA = vec3(0.299, 0.587, 0.114);

float random(vec2 seed) {
    return fract(sin(dot(seed, vec2(12.9898, 78.233))) * 43758.5453);
}

// Плеер отдаёт линейный свет, а искажения заметны глазу одинаково только после гаммы.
vec3 frame(float x, float y) {
    return sqrt(texture2D(uTexSampler, vec2(clamp(x, 0.0, 1.0), y)).rgb);
}

void main() {
    float y = vPosition.y;
    float line = floor(y * LINES);
    float tick = floor(uTime * 24.0);

    float bandCenter = 1.1 - fract(uTime * 0.05) * 4.0;
    float band = 1.0 - smoothstep(0.0, 0.05, abs(y - bandCenter));

    float shake = (random(vec2(line, tick)) - 0.5) * (0.001 + band * 0.004);
    float x = vPosition.x + shake + sin(y * 9.0 + uTime * 1.7) * 0.0006;

    vec3 center = frame(x, y);
    float luma = dot(center * 2.0 + frame(x - 0.001, y) + frame(x + 0.001, y), LUMA) * 0.25;
    vec3 tint = (frame(x - 0.003, y) + frame(x - 0.007, y)) * 0.5;
    vec3 color = luma + (tint - dot(tint, LUMA)) * 1.15;

    float grain = random(vec2(floor(vPosition.x * 480.0), line + tick)) - 0.5;
    color += grain * (0.07 + band * 0.1);
    color *= 0.95 + 0.05 * sin(y * LINES * 6.2832);
    color *= vec3(1.13, 1.1, 1.04);

    vec2 edge = vPosition - 0.5;
    color *= 1.0 - dot(edge, edge) * 0.5;

    color = clamp(color, 0.0, 1.0);
    gl_FragColor = vec4(color * color, 1.0);
}
