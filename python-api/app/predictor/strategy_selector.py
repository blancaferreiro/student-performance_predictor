
from .strategies import (
    BasicPredictionStrategy,
    DifficultyPredictionStrategy,
    HistoricalPredictionStrategy
)


# Registra las estrategias disponibles.
STRATEGIES = {
    "BASIC": BasicPredictionStrategy(),
    "DIFFICULTY": DifficultyPredictionStrategy(),
    "HISTORICAL": HistoricalPredictionStrategy()
}


# Selecciona la estrategia solicitada.
def get_strategy(strategy_name: str = "DIFFICULTY"):

    strategy_name = strategy_name.upper()

    strategy = STRATEGIES.get(strategy_name)

    if strategy is None:
        raise ValueError(f"Unknown prediction strategy: {strategy_name}")

    return strategy
