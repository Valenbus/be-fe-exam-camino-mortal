import { Component, input, output } from '@angular/core';
import { ClanDto, FighterDto } from '../../../../core/models/game.models';

/**
 * Selector de luchador para el turno del jugador. Muestra los cuatro luchadores del
 * clan humano y emite el id del elegido. Un luchador atrapado en el pantano no puede
 * elegirse (el boton queda deshabilitado); tampoco mientras juegan los bots.
 *
 * La condicion de "elegible" la decide el backend (campo selectable); el componente
 * solo la refleja.
 */
@Component({
  selector: 'app-fighter-picker',
  imports: [],
  templateUrl: './fighter-picker.html',
  styleUrl: './fighter-picker.css',
})
export class FighterPicker {
  /** Clan humano cuyos luchadores se pueden elegir. */
  readonly clan = input<ClanDto | null>(null);

  /** Deshabilita todo el selector (por ejemplo, mientras juegan los bots). */
  readonly disabled = input<boolean>(false);

  /** Emite el id del luchador elegido. */
  readonly pick = output<string>();

  /** True si el luchador no puede elegirse ahora. */
  isDisabled(fighter: FighterDto): boolean {
    return this.disabled() || !fighter.selectable;
  }

  choose(fighter: FighterDto): void {
    if (!this.isDisabled(fighter)) {
      this.pick.emit(fighter.id);
    }
  }
}
