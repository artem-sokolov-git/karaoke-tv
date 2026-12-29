// Кинескоп: строки, цветные точки и лёгкий неон — синеватые тени, розоватый свет, свечение.
precision highp float;

uniform sampler2D uTexSampler;
varying vec2 vPosition;

const float LINE_HEIGHT = 3.0;
const vec3 LUMA = vec3(0.299, 0.587, 0.114);
const vec3 SHADOW = vec3(0.07, 0.04, 0.30);
const vec3 PINK = vec3(1.0, 0.42, 0.72);
const vec3 LIGHT = vec3(1.0, 0.96, 0.92);
const float NEON = 0.22;
const float STRENGTH = 0.6;
const vec2 GLOW = vec2(0.003, 0.0053);

vec3 frame(vec2 position) {
    return texture2D(uTexSampler, clamp(position, 0.0, 1.0)).rgb;
}

void main() {
    vec3 first = frame(vPosition + GLOW);
    vec3 second = frame(vPosition - GLOW);
    vec3 third = frame(vPosition + vec2(GLOW.x, -GLOW.y));
    vec3 fourth = frame(vPosition - vec2(GLOW.x, -GLOW.y));
    vec3 center = frame(vPosition);
    vec3 around = (first + second + third + fourth) * 0.25;
    vec3 color = center * 0.85 + around * 0.4;

    float luma = dot(color, LUMA);
    vec3 tone = mix(mix(SHADOW, PINK, smoothstep(0.0, 0.6, luma)), LIGHT, smoothstep(0.55, 1.0, luma));
    color = mix(color, tone, NEON) + max(around - 0.5, 0.0) * vec3(0.25, 0.08, 0.3);

    color *= 0.86 + 0.14 * sin(gl_FragCoord.y / LINE_HEIGHT * 6.2832);
    float stripe = mod(floor(gl_FragCoord.x), 3.0);
    color *= stripe < 0.5 ? vec3(1.22, 0.88, 0.88) : stripe < 1.5 ? vec3(0.88, 1.22, 0.88) : vec3(0.88, 0.88, 1.22);

    vec2 edge = vPosition - 0.5;
    color *= 1.08 * (1.0 - dot(edge, edge) * 0.55);
    color = mix(center, color, STRENGTH);

    gl_FragColor = vec4(clamp(color, 0.0, 1.0), 1.0);
}
