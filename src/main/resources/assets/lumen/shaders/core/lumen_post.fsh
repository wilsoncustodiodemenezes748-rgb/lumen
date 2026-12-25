#version 150

uniform sampler2D Sampler0; // cor
uniform sampler2D Sampler1; // profundidade
uniform mat4 ViewProj;
uniform mat4 InvViewProj;
uniform vec3 CamPos;
uniform float Time;
uniform float Puddles;
uniform float Reflect;
uniform float Rain;
uniform float Blur;
uniform float BlurStart;

in vec2 uv;
out vec4 fragColor;

float hash(vec2 p) {
    return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453);
}

float noise(vec2 p) {
    vec2 i = floor(p), f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(hash(i), hash(i + vec2(1, 0)), f.x),
               mix(hash(i + vec2(0, 1)), hash(i + vec2(1, 1)), f.x), f.y);
}

// Posição relativa à câmera.
vec3 position(vec2 at, float depth) {
    vec4 p = InvViewProj * vec4(vec3(at, depth) * 2.0 - 1.0, 1.0);
    return p.xyz / p.w;
}

// Ondinhas das gotas: inclinação da superfície.
vec2 ripples(vec2 p) {
    vec2 slope = vec2(0.0);
    for (int i = 0; i < 2; i++) {
        vec2 q = p * 1.6 + float(i) * 0.5;
        vec2 cell = floor(q);
        float t = fract(Time * 0.9 + hash(cell));
        vec2 d = fract(q) - 0.5;
        float r = length(d);
        float wave = sin((r - t * 0.5) * 45.0) * smoothstep(0.08, 0.0, abs(r - t * 0.5)) * (1.0 - t);
        slope += d / max(r, 0.001) * wave;
    }
    return slope;
}

vec3 reflection(vec3 start, vec3 dir, vec3 fallback) {
    float dist = 0.15;
    for (int i = 0; i < 40; i++) {
        vec3 p = start + dir * dist;
        vec4 clip = ViewProj * vec4(p, 1.0);
        if (clip.w <= 0.0) break;
        vec2 at = clip.xy / clip.w * 0.5 + 0.5;
        if (at.x < 0.0 || at.x > 1.0 || at.y < 0.0 || at.y > 1.0) break;
        float depth = texture(Sampler1, at).r;
        if (depth < 1.0) {
            float behind = length(p) - length(position(at, depth));
            if (behind > 0.0 && behind < 0.4 + dist * 0.15) return texture(Sampler0, at).rgb;
        }
        dist *= 1.14;
    }
    return fallback;
}

void main() {
    vec3 color = texture(Sampler0, uv).rgb;
    float depth = texture(Sampler1, uv).r;
    vec3 pos = position(uv, depth);
    float dist = depth < 1.0 ? length(pos) : 1000.0;

    if (Blur > 0.0 && depth < 1.0) {
        float amount = smoothstep(BlurStart, BlurStart * 2.0, dist) * Blur;
        if (amount > 0.0) {
            vec2 px = amount / vec2(textureSize(Sampler0, 0));
            vec3 sum = color;
            for (int i = 0; i < 16; i++) {
                float a = float(i) * 2.39996;
                sum += texture(Sampler0, uv + vec2(cos(a), sin(a)) * px * (1.0 + float(i) * 0.35)).rgb;
            }
            color = sum / 17.0;
        }
    }

    if (Puddles > 0.0 && depth < 1.0 && dist < 48.0) {
        vec3 normal = normalize(cross(dFdx(pos), dFdy(pos)));
        if (abs(normal.y) > 0.95 && pos.y < -0.2) {
            vec3 world = pos + CamPos;
            float n = noise(world.xz * 0.35) * 0.7 + noise(world.xz * 1.1) * 0.3;
            float mask = smoothstep(1.0 - Puddles, 1.08 - Puddles, n) * (1.0 - smoothstep(32.0, 48.0, dist));
            if (mask > 0.0) {
                vec2 slope = ripples(world.xz) * 0.12;
                vec3 up = normalize(vec3(slope.x, 1.0, slope.y));
                vec3 view = normalize(pos);
                vec3 mirrored = reflection(pos + vec3(0.0, 0.02, 0.0), reflect(view, up), color * 1.3 + 0.08);
                float fresnel = 0.25 + 0.75 * pow(1.0 - max(dot(-view, up), 0.0), 3.0);
                color = mix(color, mix(color * 0.55, mirrored, clamp(fresnel * Reflect, 0.0, 1.0)), mask);
            }
        }
    }

    if (Rain > 0.0) {
        vec3 ray = normalize(position(uv, 1.0));
        float angle = atan(ray.z, ray.x);
        for (int i = 0; i < 4; i++) {
            float layer = 2.0 + float(i) * 3.0;
            if (dist < layer) break;
            float columns = 70.0 + float(i) * 45.0;
            float column = floor(angle * columns);
            float height = ray.y / max(length(ray.xz), 0.05);
            float fall = height * (5.0 + float(i) * 2.0) + Time * (11.0 - float(i)) + hash(vec2(column, i)) * 17.0;
            float drop = step(1.0 - 0.12 * Rain, hash(vec2(column, floor(fall))));
            float thin = 1.0 - abs(fract(angle * columns) - 0.5) * 2.0;
            float streak = drop * smoothstep(0.55, 1.0, thin) * sin(fract(fall) * 3.14159);
            color += vec3(0.55, 0.62, 0.75) * streak * 0.35 * (1.0 - float(i) * 0.18);
        }
    }

    fragColor = vec4(color, 1.0);
}
