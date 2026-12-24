// Неон: тени уходят в синеву, света в розовый, яркие огни светятся.
precision highp float;

uniform sampler2D uTexSampler;
varying vec2 vPosition;

const vec3 LUMA = vec3(0.299, 0.587, 0.114);
const vec3 SHADOW = vec3(0.07, 0.04, 0.30);
const vec3 PINK = vec3(1.0, 0.42, 0.72);
const vec3 LIGHT = vec3(1.0, 0.96, 0.92);
const vec2 NEAR = vec2(0.006, 0.0107);
const vec2 FAR = vec2(0.0084, 0.015);

// Плеер отдаёт линейный свет, а цвета подобраны для глаза, то есть после гаммы.
vec3 frame(vec2 position) {
    return sqrt(texture2D(uTexSampler, clamp(position, 0.0, 1.0)).rgb);
}

void main() {
    vec3 color = frame(vPosition);
    float luma = dot(color, LUMA);
    vec3 tone = mix(SHADOW, PINK, smoothstep(0.0, 0.6, luma));
    tone = mix(tone, LIGHT, smoothstep(0.55, 1.0, luma));

    vec3 near = frame(vPosition + vec2(NEAR.x, 0.0)) + frame(vPosition - vec2(NEAR.x, 0.0)) +
        frame(vPosition + vec2(0.0, NEAR.y)) + frame(vPosition - vec2(0.0, NEAR.y));
    vec3 far = frame(vPosition + FAR) + frame(vPosition - FAR) +
        frame(vPosition + vec2(FAR.x, -FAR.y)) + frame(vPosition - vec2(FAR.x, -FAR.y));
    vec3 glow = max(max(near, far) * 0.25 - 0.6, 0.0);

    color = mix(color, tone, 0.42) + glow * vec3(0.4, 0.12, 0.45);
    vec2 edge = vPosition - 0.5;
    color *= 1.0 - dot(edge, edge) * 0.6;

    color = clamp(color, 0.0, 1.0);
    gl_FragColor = vec4(color * color, 1.0);
}
