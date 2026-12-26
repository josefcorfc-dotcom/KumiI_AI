package com.example.kumiengine.ml

import kotlin.math.exp

enum class ActivationType {
    SIGMOID,
    LINEAR
}

data class TrainingPoint(
    val x: Double,
    val y: Double
)

data class TrainingSnapshot(
    val activation: ActivationType = ActivationType.SIGMOID,
    val epoch: Int = 0,
    val maxEpochs: Int = 500,
    val weight: Double = -0.8,
    val bias: Double = 0.6,
    val learningRate: Double = 0.35,
    val loss: Double = 0.0,
    val gradWeight: Double = 0.0,
    val gradBias: Double = 0.0,
    val lossHistory: List<Double> = emptyList(),
    val dataset: List<TrainingPoint> = emptyList(),
    val isRunning: Boolean = false,
    val hasOverflowed: Boolean = false
)

/**
 * Pure Kotlin single-neuron gradient descent trainer implementing:
 * 1. Forward propagation: z = w * x + b, a = activation(z)
 * 2. Mean Squared Error (MSE): L = (1/m) * sum((y - a)^2)
 * 3. Gradient descent: w <- w - alpha * dL/dw, b <- b - alpha * dL/db
 */
object SingleNeuronTrainer {

    private const val MAX_STABLE_MAGNITUDE = 1e6

    val sigmoidDataset: List<TrainingPoint> = listOf(
        TrainingPoint(-2.2, 0.04),
        TrainingPoint(-1.4, 0.10),
        TrainingPoint(-0.6, 0.24),
        TrainingPoint(0.2, 0.52),
        TrainingPoint(0.9, 0.80),
        TrainingPoint(1.6, 0.92),
        TrainingPoint(2.3, 0.97)
    )

    val linearDataset: List<TrainingPoint> = listOf(
        TrainingPoint(-2.0, -3.1),
        TrainingPoint(-1.2, -1.3),
        TrainingPoint(-0.4, 0.1),
        TrainingPoint(0.4, 1.9),
        TrainingPoint(1.2, 3.3),
        TrainingPoint(2.0, 5.1)
    )

    fun createInitialState(
        activation: ActivationType = ActivationType.SIGMOID,
        learningRate: Double? = null
    ): TrainingSnapshot {
        val dataset = datasetFor(activation)
        val initialW = if (activation == ActivationType.SIGMOID) -0.8 else -0.4
        val initialB = if (activation == ActivationType.SIGMOID) 0.6 else -0.5
        val initialLr = learningRate ?: if (activation == ActivationType.SIGMOID) 0.45 else 0.12
        val (loss, dW, dB) = evaluate(dataset, initialW, initialB, activation)

        return TrainingSnapshot(
            activation = activation,
            epoch = 0,
            weight = initialW,
            bias = initialB,
            learningRate = initialLr,
            loss = loss,
            gradWeight = dW,
            gradBias = dB,
            lossHistory = listOf(loss),
            dataset = dataset,
            isRunning = false,
            hasOverflowed = false
        )
    }

    fun datasetFor(activation: ActivationType): List<TrainingPoint> = when (activation) {
        ActivationType.SIGMOID -> sigmoidDataset
        ActivationType.LINEAR -> linearDataset
    }

    fun predict(x: Double, weight: Double, bias: Double, activation: ActivationType): Double {
        val z = weight * x + bias
        return when (activation) {
            ActivationType.SIGMOID -> stableSigmoid(z)
            ActivationType.LINEAR -> z
        }
    }

    private fun stableSigmoid(z: Double): Double {
        val clamped = z.coerceIn(-40.0, 40.0)
        return 1.0 / (1.0 + exp(-clamped))
    }

    /**
     * Computes MSE loss and exact partial derivatives (dL/dw, dL/db).
     */
    fun evaluate(
        dataset: List<TrainingPoint>,
        weight: Double,
        bias: Double,
        activation: ActivationType
    ): Triple<Double, Double, Double> {
        if (dataset.isEmpty()) return Triple(0.0, 0.0, 0.0)
        val m = dataset.size.toDouble()
        var sumSqError = 0.0
        var sumGradW = 0.0
        var sumGradB = 0.0

        for (point in dataset) {
            val prediction = predict(point.x, weight, bias, activation)
            val error = prediction - point.y
            sumSqError += error * error

            val localDerivative = when (activation) {
                ActivationType.SIGMOID -> prediction * (1.0 - prediction)
                ActivationType.LINEAR -> 1.0
            }
            val dLdz = (2.0 / m) * error * localDerivative
            sumGradW += dLdz * point.x
            sumGradB += dLdz
        }

        val mse = sumSqError / m
        return Triple(mse, sumGradW, sumGradB)
    }

    fun step(state: TrainingSnapshot): TrainingSnapshot {
        if (state.hasOverflowed || state.epoch >= state.maxEpochs) {
            return state.copy(isRunning = false)
        }

        val (_, dW, dB) = evaluate(state.dataset, state.weight, state.bias, state.activation)
        val newW = state.weight - state.learningRate * dW
        val newB = state.bias - state.learningRate * dB

        if (!newW.isFinite() || !newB.isFinite() ||
            kotlin.math.abs(newW) > MAX_STABLE_MAGNITUDE ||
            kotlin.math.abs(newB) > MAX_STABLE_MAGNITUDE
        ) {
            return state.copy(
                gradWeight = dW,
                gradBias = dB,
                isRunning = false,
                hasOverflowed = true
            )
        }

        val (newLoss, nextDW, nextDB) = evaluate(state.dataset, newW, newB, state.activation)
        if (!newLoss.isFinite() || newLoss > MAX_STABLE_MAGNITUDE) {
            return state.copy(
                weight = newW,
                bias = newB,
                gradWeight = nextDW,
                gradBias = nextDB,
                isRunning = false,
                hasOverflowed = true
            )
        }

        val nextHistory = (state.lossHistory + newLoss).takeLast(120)
        val nextEpoch = state.epoch + 1
        val reachedLimit = nextEpoch >= state.maxEpochs

        return state.copy(
            epoch = nextEpoch,
            weight = newW,
            bias = newB,
            loss = newLoss,
            gradWeight = nextDW,
            gradBias = nextDB,
            lossHistory = nextHistory,
            isRunning = state.isRunning && !reachedLimit,
            hasOverflowed = false
        )
    }
}
