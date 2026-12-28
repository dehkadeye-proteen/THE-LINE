package com.theline.core;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.badlogic.gdx.physics.box2d.*;
import com.theline.engine.CharacterBalanceModel;

/**
 * First authored visual pass for THE LINE: The Missing Bridge.
 * All artwork is original procedural vector art; no external assets or network
 * access are required. The scene is deliberately composed for a landscape phone.
 */
public final class TheLineGame extends ApplicationAdapter {
    private static final float WORLD_W = 16f;
    private static final float WORLD_H = 9f;
    private static final float GAP_LEFT = 5.8f;
    private static final float GAP_RIGHT = 10.2f;
    private static final float MOVE_SPEED = 3.15f;
    private static final float INK_R = 0.105f, INK_G = 0.105f, INK_B = 0.12f;

    private ShapeRenderer shapes;
    private SpriteBatch batch;
    private BitmapFont font;
    private OrthographicCamera camera;
    private Viewport viewport;
    private World world;
    private Body boy;
    private final Array<Body> drawnBodies = new Array<>();
    private final Array<Vector2> stroke = new Array<>();
    private final Array<Vector2> committedLines = new Array<>();
    private final CharacterBalanceModel balanceModel = new CharacterBalanceModel();
    private CharacterBalanceModel.Pose pose;
    private boolean drawing;
    private int moveDirection;
    private boolean reunion;
    private float reunionTime;
    private float sceneTime;
    private float previousBridgeTilt;

    @Override public void create() {
        shapes = new ShapeRenderer();
        batch = new SpriteBatch();
        font = new BitmapFont();
        font.setUseIntegerPositions(false);
        camera = new OrthographicCamera();
        viewport = new FitViewport(WORLD_W, WORLD_H, camera);
        viewport.apply(true);
        camera.position.set(WORLD_W * 0.5f, WORLD_H * 0.5f, 0f);
        camera.update();

        Box2D.init();
        world = new World(new Vector2(0f, -9.8f), true);
        createGround();
        boy = createBoy();
        pose = balanceModel.update(0f, 0f, 1f / 60f);

        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override public boolean touchDown(int sx, int sy, int pointer, int button) {
                if (button == Input.Buttons.RIGHT || reunion) return false;
                Vector2 p = worldPoint(sx, sy);
                if (p.y < 1.25f) {
                    if (p.x < 2.1f) moveDirection = -1;
                    else if (p.x < 4.1f) moveDirection = 1;
                    else if (p.x > 13.9f) clearDrawnLines();
                    else if (p.x > 11.7f) resetScene();
                    return true;
                }
                drawing = true;
                stroke.clear();
                stroke.add(p);
                return true;
            }
            @Override public boolean touchDragged(int sx, int sy, int pointer) {
                if (!drawing) return false;
                Vector2 p = worldPoint(sx, sy);
                if (stroke.size == 0 || stroke.peek().dst2(p) > 0.018f) {
                    if (stroke.size < 256) stroke.add(p);
                }
                return true;
            }
            @Override public boolean touchUp(int sx, int sy, int pointer, int button) {
                moveDirection = 0;
                if (!drawing) return true;
                drawing = false;
                Vector2 p = worldPoint(sx, sy);
                if (stroke.size < 256 && (stroke.size == 0 || stroke.peek().dst2(p) > 0.01f)) stroke.add(p);
                commitStroke();
                return true;
            }
            @Override public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.R) resetScene();
                if (keycode == Input.Keys.C) clearDrawnLines();
                if (keycode == Input.Keys.LEFT || keycode == Input.Keys.A) moveDirection = -1;
                if (keycode == Input.Keys.RIGHT || keycode == Input.Keys.D) moveDirection = 1;
                return true;
            }
            @Override public boolean keyUp(int keycode) {
                if (keycode == Input.Keys.LEFT || keycode == Input.Keys.RIGHT
                        || keycode == Input.Keys.A || keycode == Input.Keys.D) moveDirection = 0;
                return true;
            }
        });
    }

    private Vector2 worldPoint(int sx, int sy) {
        Vector2 p = new Vector2(sx, sy);
        viewport.unproject(p);
        return p;
    }

    private void createGround() {
        Body ground = world.createBody(new BodyDef());
        EdgeShape edge = new EdgeShape();
        edge.set(0.25f, 1.0f, GAP_LEFT, 1.0f);
        ground.createFixture(edge, 0f);
        edge.set(GAP_RIGHT, 1.0f, 15.75f, 1.0f);
        ground.createFixture(edge, 0f);
        edge.dispose();
    }

    private Body createBoy() {
        BodyDef bd = new BodyDef();
        bd.type = BodyDef.BodyType.DynamicBody;
        bd.position.set(2.35f, 1.8f);
        Body body = world.createBody(bd);
        CircleShape shape = new CircleShape();
        shape.setRadius(0.24f);
        FixtureDef fd = new FixtureDef();
        fd.shape = shape;
        fd.density = 1f;
        fd.friction = 0.92f;
        body.createFixture(fd);
        shape.dispose();
        body.setFixedRotation(true);
        return body;
    }

    private void commitStroke() {
        if (stroke.size < 2) { stroke.clear(); return; }
        Body lineBody = world.createBody(new BodyDef());
        for (int i = 1; i < stroke.size; i++) {
            Vector2 a = stroke.get(i - 1), b = stroke.get(i);
            Vector2 delta = new Vector2(b).sub(a);
            float length = delta.len();
            if (length < 0.07f) continue;
            PolygonShape segment = new PolygonShape();
            segment.setAsBox(length * 0.5f, 0.065f,
                    new Vector2((a.x + b.x) * 0.5f, (a.y + b.y) * 0.5f), delta.angleRad());
            FixtureDef fd = new FixtureDef();
            fd.shape = segment;
            fd.friction = 0.95f;
            lineBody.createFixture(fd);
            segment.dispose();
        }
        if (lineBody.getFixtureList().size > 0) drawnBodies.add(lineBody);
        else world.destroyBody(lineBody);
        for (Vector2 p : stroke) committedLines.add(new Vector2(p));
        stroke.clear();
    }

    private void clearDrawnLines() {
        if (reunion) return;
        for (Body body : drawnBodies) world.destroyBody(body);
        drawnBodies.clear();
        committedLines.clear();
        balanceModel.reset();
    }

    private void resetScene() {
        reunion = false;
        reunionTime = 0f;
        moveDirection = 0;
        balanceModel.reset();
        previousBridgeTilt = 0f;
        boy.setLinearVelocity(0f, 0f);
        boy.setAngularVelocity(0f);
        boy.setTransform(2.35f, 1.8f, 0f);
    }

    private float bridgeTiltAt(float x) {
        float bestDistance = Float.MAX_VALUE;
        float result = 0f;
        for (int i = 1; i < committedLines.size; i++) {
            Vector2 a = committedLines.get(i - 1), b = committedLines.get(i);
            float minX = Math.min(a.x, b.x) - 0.28f;
            float maxX = Math.max(a.x, b.x) + 0.28f;
            if (x < minX || x > maxX) continue;
            float distance = Math.abs((a.x + b.x) * 0.5f - x);
            if (distance < bestDistance) {
                bestDistance = distance;
                result = MathUtils.atan2(b.y - a.y, b.x - a.x);
            }
        }
        return result;
    }

    private void updateScene(float delta) {
        sceneTime += delta;
        float tilt = bridgeTiltAt(boy.getPosition().x);
        float angularVelocity = (tilt - previousBridgeTilt) / Math.max(delta, 0.001f);
        previousBridgeTilt = tilt;
        pose = balanceModel.update(tilt, angularVelocity, delta);

        if (!reunion) {
            float horizontal = moveDirection * MOVE_SPEED;
            if (Gdx.input.isKeyPressed(Input.Keys.LEFT) || Gdx.input.isKeyPressed(Input.Keys.A)) horizontal = -MOVE_SPEED;
            if (Gdx.input.isKeyPressed(Input.Keys.RIGHT) || Gdx.input.isKeyPressed(Input.Keys.D)) horizontal = MOVE_SPEED;
            boy.setLinearVelocity(horizontal, boy.getLinearVelocity().y);
            if (boy.getPosition().x >= 11.35f && boy.getPosition().y > 0.55f) {
                reunion = true;
                reunionTime = 0f;
                moveDirection = 0;
                boy.setLinearVelocity(0f, 0f);
            } else if (boy.getPosition().y < -1.5f) {
                resetScene();
            }
        } else {
            reunionTime += delta;
            boy.setLinearVelocity(0f, 0f);
        }
    }

    @Override public void render() {
        float delta = Math.min(Gdx.graphics.getDeltaTime(), 1f / 30f);
        updateScene(delta);
        world.step(1f / 60f, 6, 2);

        Gdx.gl.glClearColor(0.94f, 0.91f, 0.84f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        camera.update();
        shapes.setProjectionMatrix(camera.combined);

        drawLandscape();
        drawPlatforms();
        drawBridge();
        drawCharacters();
        drawControls();
        drawCopy();
    }

    private void drawLandscape() {
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        // Warm paper field with restrained, layered scenery.
        shapes.setColor(0.94f, 0.91f, 0.84f, 1f);
        shapes.rect(0f, 0f, WORLD_W, WORLD_H);
        shapes.setColor(0.88f, 0.85f, 0.76f, 1f);
        shapes.circle(13.45f, 6.55f, 0.72f, 48);
        shapes.setColor(0.84f, 0.85f, 0.76f, 1f);
        shapes.circle(1.0f, 5.25f, 1.8f, 48);
        shapes.circle(3.0f, 5.15f, 1.35f, 48);
        shapes.circle(14.2f, 5.0f, 1.65f, 48);
        shapes.circle(16.0f, 5.25f, 1.45f, 48);
        shapes.setColor(0.77f, 0.79f, 0.68f, 1f);
        shapes.circle(0.0f, 3.7f, 1.8f, 48);
        shapes.circle(2.3f, 3.45f, 1.35f, 48);
        shapes.circle(15.0f, 3.55f, 1.55f, 48);
        shapes.circle(16.0f, 3.9f, 1.45f, 48);
        // Tiny drifting clouds, deliberately low contrast.
        shapes.setColor(0.98f, 0.96f, 0.91f, 1f);
        cloud(4.0f, 6.65f, 0.42f);
        cloud(9.2f, 7.15f, 0.34f);
        shapes.end();

        shapes.begin(ShapeRenderer.ShapeType.Line);
        shapes.setColor(0.73f, 0.71f, 0.62f, 0.55f);
        for (int i = 0; i < 13; i++) {
            float x = 0.55f + i * 1.23f;
            shapes.line(x, 0.2f, x + 0.34f, 0.2f + (i % 3) * 0.08f);
        }
        shapes.end();
    }

    private void cloud(float x, float y, float s) {
        shapes.circle(x, y, s * 0.55f, 24);
        shapes.circle(x + s * 0.48f, y + s * 0.16f, s * 0.72f, 24);
        shapes.circle(x + s, y, s * 0.52f, 24);
        shapes.rect(x, y - s * 0.32f, s, s * 0.55f);
    }

    private void drawPlatforms() {
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        // Deep soil sides give the two banks weight and a readable silhouette.
        shapes.setColor(0.34f, 0.29f, 0.25f, 1f);
        shapes.rect(0.25f, 0.18f, GAP_LEFT - 0.25f, 0.86f);
        shapes.rect(GAP_RIGHT, 0.18f, 15.75f - GAP_RIGHT, 0.86f);
        shapes.setColor(0.76f, 0.62f, 0.43f, 1f);
        shapes.rect(0.25f, 0.84f, GAP_LEFT - 0.25f, 0.20f);
        shapes.rect(GAP_RIGHT, 0.84f, 15.75f - GAP_RIGHT, 0.20f);
        shapes.setColor(0.96f, 0.88f, 0.70f, 1f);
        shapes.rect(0.25f, 1.0f, GAP_LEFT - 0.25f, 0.12f);
        shapes.rect(GAP_RIGHT, 1.0f, 15.75f - GAP_RIGHT, 0.12f);
        // A few stones and tufts make each bank feel authored, not like a debug edge.
        shapes.setColor(0.58f, 0.49f, 0.39f, 1f);
        shapes.ellipse(1.05f, 0.44f, 0.48f, 0.20f);
        shapes.ellipse(4.75f, 0.40f, 0.36f, 0.16f);
        shapes.ellipse(11.25f, 0.42f, 0.44f, 0.18f);
        shapes.ellipse(14.95f, 0.40f, 0.52f, 0.20f);
        shapes.end();

        shapes.begin(ShapeRenderer.ShapeType.Line);
        shapes.setColor(INK_R, INK_G, INK_B, 1f);
        shapes.line(0.25f, 1.12f, GAP_LEFT, 1.12f);
        shapes.line(GAP_RIGHT, 1.12f, 15.75f, 1.12f);
        for (int i = 0; i < 7; i++) {
            float x = 0.65f + i * 0.72f;
            shapes.line(x, 1.11f, x - 0.12f, 1.28f + (i % 2) * 0.04f);
            shapes.line(x, 1.11f, x + 0.13f, 1.24f);
        }
        for (int i = 0; i < 6; i++) {
            float x = 10.65f + i * 0.78f;
            shapes.line(x, 1.11f, x - 0.10f, 1.27f);
            shapes.line(x, 1.11f, x + 0.14f, 1.25f);
        }
        shapes.end();
    }

    private void drawBridge() {
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        for (int i = 1; i < committedLines.size; i++) {
            capsuleLine(committedLines.get(i - 1), committedLines.get(i), 0.15f, 0.18f, 0.16f, 0.14f, 1f);
            capsuleLine(committedLines.get(i - 1), committedLines.get(i), 0.085f, 0.94f, 0.79f, 0.58f, 1f);
        }
        for (int i = 1; i < stroke.size; i++) {
            capsuleLine(stroke.get(i - 1), stroke.get(i), 0.075f, 0.12f, 0.12f, 0.12f, 0.75f);
        }
        shapes.end();
    }

    private void capsuleLine(Vector2 a, Vector2 b, float width, float r, float g, float blue, float alpha) {
        shapes.setColor(r, g, blue, alpha);
        shapes.rectLine(a, b, width);
        shapes.circle(a.x, a.y, width * 0.5f, 16);
        shapes.circle(b.x, b.y, width * 0.5f, 16);
    }

    private void drawCharacters() {
        float bx = boy.getPosition().x;
        float by = boy.getPosition().y;
        float bob = reunion ? Math.max(0f, MathUtils.sin(reunionTime * 7f)) * 0.12f
                : MathUtils.sin(sceneTime * 3.2f) * 0.025f;
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        drawBoy(bx, by + bob, pose == null ? 0f : pose.lean(),
                pose == null ? 0.2f : pose.armSpread(), reunionTime);
        float wag = reunion ? MathUtils.sin(reunionTime * 17f) : MathUtils.sin(sceneTime * 2.4f) * 0.15f;
        drawDog(12.25f, 1.28f, wag);
        if (reunion) drawFriendshipMarks(11.85f, 2.55f, reunionTime);
        shapes.end();
    }

    private void drawBoy(float x, float y, float lean, float armSpread, float time) {
        float tilt = lean * 0.45f;
        float headX = x + tilt * 0.28f;
        float headY = y + 0.92f;
        float shoulderX = x;
        float shoulderY = y + 0.53f;
        float hipY = y + 0.05f;

        // Legs and shoes, dark ink underneath the warm tunic.
        capsuleLine(new Vector2(x - 0.07f, hipY), new Vector2(x - 0.22f, y - 0.35f), 0.105f, INK_R, INK_G, INK_B, 1f);
        capsuleLine(new Vector2(x + 0.07f, hipY), new Vector2(x + 0.19f, y - 0.34f), 0.105f, INK_R, INK_G, INK_B, 1f);
        capsuleLine(new Vector2(x - 0.22f, y - 0.35f), new Vector2(x - 0.36f, y - 0.37f), 0.12f, 0.20f, 0.18f, 0.17f, 1f);
        capsuleLine(new Vector2(x + 0.19f, y - 0.34f), new Vector2(x + 0.34f, y - 0.36f), 0.12f, 0.20f, 0.18f, 0.17f, 1f);

        // Arms react to balance. The pose model changes their reach and torso lean.
        float reach = 0.30f + armSpread * 0.28f;
        capsuleLine(new Vector2(shoulderX - 0.17f, shoulderY),
                new Vector2(x - reach - tilt * 0.18f, y + 0.26f + armSpread * 0.12f),
                0.105f, INK_R, INK_G, INK_B, 1f);
        capsuleLine(new Vector2(shoulderX + 0.17f, shoulderY),
                new Vector2(x + reach - tilt * 0.18f, y + 0.29f - armSpread * 0.08f),
                0.105f, INK_R, INK_G, INK_B, 1f);
        shapes.setColor(0.96f, 0.78f, 0.60f, 1f);
        shapes.circle(x - reach - tilt * 0.18f, y + 0.26f + armSpread * 0.12f, 0.075f, 20);
        shapes.circle(x + reach - tilt * 0.18f, y + 0.29f - armSpread * 0.08f, 0.075f, 20);

        // Rounded tunic, with a separate dark contour.
        shapes.setColor(INK_R, INK_G, INK_B, 1f);
        shapes.circle(x, y + 0.29f, 0.28f, 28);
        shapes.rect(x - 0.25f, y + 0.04f, 0.50f, 0.34f);
        shapes.setColor(0.82f, 0.43f, 0.27f, 1f);
        shapes.circle(x, y + 0.30f, 0.235f, 28);
        shapes.rect(x - 0.205f, y + 0.08f, 0.41f, 0.29f);

        // Neck and face: intentionally no mouth or nose, only two tiny eyes.
        shapes.setColor(0.96f, 0.78f, 0.60f, 1f);
        shapes.rect(headX - 0.075f, y + 0.60f, 0.15f, 0.20f);
        shapes.circle(headX, headY, 0.30f, 36);
        shapes.setColor(INK_R, INK_G, INK_B, 1f);
        shapes.circle(headX, headY + 0.015f, 0.315f, 36);
        shapes.setColor(0.96f, 0.78f, 0.60f, 1f);
        shapes.circle(headX, headY + 0.015f, 0.275f, 36);
        // Curly silhouette: distinct, irregular curls rather than a plain circle.
        shapes.setColor(INK_R, INK_G, INK_B, 1f);
        shapes.circle(headX - 0.22f, headY + 0.19f, 0.15f, 24);
        shapes.circle(headX - 0.08f, headY + 0.30f, 0.16f, 24);
        shapes.circle(headX + 0.09f, headY + 0.31f, 0.16f, 24);
        shapes.circle(headX + 0.23f, headY + 0.19f, 0.14f, 24);
        shapes.circle(headX + 0.27f, headY + 0.06f, 0.105f, 20);
        shapes.circle(headX - 0.27f, headY + 0.06f, 0.105f, 20);
        shapes.setColor(0.96f, 0.78f, 0.60f, 1f);
        shapes.circle(headX - 0.19f, headY + 0.12f, 0.085f, 20);
        shapes.circle(headX - 0.07f, headY + 0.23f, 0.09f, 20);
        shapes.circle(headX + 0.10f, headY + 0.23f, 0.09f, 20);
        shapes.circle(headX + 0.22f, headY + 0.12f, 0.075f, 20);
        shapes.setColor(INK_R, INK_G, INK_B, 1f);
        shapes.circle(headX - 0.09f, headY + 0.005f, 0.025f, 12);
        shapes.circle(headX + 0.09f, headY + 0.005f, 0.025f, 12);
    }

    private void drawDog(float x, float y, float wag) {
        // Tail first, behind the body.
        capsuleLine(new Vector2(x - 0.28f, y + 0.33f),
                new Vector2(x - 0.52f, y + 0.48f + wag * 0.28f), 0.10f, 0.48f, 0.31f, 0.20f, 1f);
        // Four short legs.
        for (int i = 0; i < 4; i++) {
            float lx = x - 0.22f + i * 0.15f;
            capsuleLine(new Vector2(lx, y + 0.18f), new Vector2(lx + (i % 2 == 0 ? -0.02f : 0.03f), y - 0.12f),
                    0.10f, 0.48f, 0.31f, 0.20f, 1f);
        }
        shapes.setColor(0.48f, 0.31f, 0.20f, 1f);
        shapes.circle(x, y + 0.32f, 0.32f, 32);
        shapes.circle(x + 0.29f, y + 0.51f, 0.22f, 28);
        shapes.setColor(0.88f, 0.69f, 0.46f, 1f);
        shapes.circle(x + 0.30f, y + 0.48f, 0.175f, 28);
        // Floppy ears and muzzle.
        shapes.setColor(0.34f, 0.22f, 0.16f, 1f);
        shapes.circle(x + 0.14f, y + 0.65f, 0.12f, 20);
        shapes.circle(x + 0.46f, y + 0.65f, 0.12f, 20);
        shapes.setColor(0.48f, 0.31f, 0.20f, 1f);
        shapes.circle(x + 0.32f, y + 0.37f, 0.12f, 20);
        shapes.setColor(0.96f, 0.84f, 0.67f, 1f);
        shapes.circle(x + 0.43f, y + 0.39f, 0.105f, 20);
        shapes.setColor(INK_R, INK_G, INK_B, 1f);
        shapes.circle(x + 0.37f, y + 0.53f, 0.022f, 12);
        shapes.circle(x + 0.51f, y + 0.53f, 0.022f, 12);
        shapes.circle(x + 0.54f, y + 0.39f, 0.035f, 12);
    }

    private void drawFriendshipMarks(float x, float y, float time) {
        float pulse = 0.08f + Math.max(0f, MathUtils.sin(time * 5f)) * 0.09f;
        shapes.setColor(0.86f, 0.48f, 0.27f, 1f);
        shapes.circle(x, y + pulse, 0.055f, 16);
        shapes.circle(x + 0.32f, y + 0.24f + pulse, 0.045f, 16);
        shapes.circle(x - 0.27f, y + 0.30f + pulse, 0.04f, 16);
    }

    private void drawControls() {
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        pill(0.38f, 0.24f, 1.45f, 0.66f, 0.20f, 0.19f, 0.18f, 0.92f);
        pill(2.02f, 0.24f, 1.45f, 0.66f, 0.20f, 0.19f, 0.18f, 0.92f);
        pill(12.0f, 0.24f, 1.55f, 0.66f, 0.20f, 0.19f, 0.18f, 0.92f);
        pill(13.72f, 0.24f, 1.88f, 0.66f, 0.20f, 0.19f, 0.18f, 0.92f);
        shapes.end();

        shapes.begin(ShapeRenderer.ShapeType.Line);
        shapes.setColor(0.97f, 0.92f, 0.82f, 1f);
        shapes.line(0.92f, 0.57f, 1.28f, 0.57f);
        shapes.line(1.10f, 0.75f, 1.10f, 0.39f);
        shapes.line(2.55f, 0.57f, 2.95f, 0.57f);
        shapes.line(2.75f, 0.77f, 2.75f, 0.37f);
        shapes.line(12.48f, 0.57f, 13.08f, 0.57f);
        shapes.line(12.78f, 0.87f, 12.78f, 0.27f);
        shapes.line(14.30f, 0.57f, 15.00f, 0.57f);
        shapes.end();
    }

    private void pill(float x, float y, float w, float h, float r, float g, float b, float a) {
        shapes.setColor(r, g, b, a);
        shapes.rect(x + h * 0.5f, y, w - h, h);
        shapes.circle(x + h * 0.5f, y + h * 0.5f, h * 0.5f, 24);
        shapes.circle(x + w - h * 0.5f, y + h * 0.5f, h * 0.5f, 24);
    }

    private void drawCopy() {
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        font.getData().setScale(0.92f);
        font.setColor(0.18f, 0.17f, 0.15f, 0.88f);
        if (reunion) {
            font.draw(batch, "A new friend.", 7.05f, 8.18f);
        } else {
            font.draw(batch, "THE MISSING BRIDGE", 6.25f, 8.24f);
            font.getData().setScale(0.68f);
            font.setColor(0.31f, 0.29f, 0.25f, 0.82f);
            font.draw(batch, "Draw a line across the gap", 6.35f, 7.82f);
        }
        batch.end();
        font.getData().setScale(1f);
    }

    @Override public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override public void dispose() {
        if (world != null) world.dispose();
        if (shapes != null) shapes.dispose();
        if (batch != null) batch.dispose();
        if (font != null) font.dispose();
    }
}
