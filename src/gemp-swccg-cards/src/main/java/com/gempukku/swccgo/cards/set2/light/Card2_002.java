package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.cards.AbstractAlien;
import com.gempukku.swccgo.cards.SideOrOwner;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.evaluators.BaseEvaluator;
import com.gempukku.swccgo.logic.modifiers.DefinedByGameTextDeployCostModifier;
import com.gempukku.swccgo.logic.modifiers.DefinedByGameTextForfeitModifier;
import com.gempukku.swccgo.logic.modifiers.DefinedByGameTextPowerModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;

import java.util.LinkedList;
import java.util.List;


/**
 * Set: A New Hope
 * Type: Character
 * Subtype: Alien
 * Title: Brainiac
 */
public class Card2_002 extends AbstractAlien {
    public Card2_002() {
        super(Side.LIGHT, Math.PI, null, null, 3, null, "Brainiac", Uniqueness.UNIQUE, ExpansionSet.A_NEW_HOPE, Rarity.R1);
        setLore("BoShek nicknamed this male Siniteen 'Brainiac' due to his ability to calculate hyperspace coordinates in his head. 'He's the brains, sweetheart!'");
        setGameText("* Power = √(3(X-Y)+2(A-B)+π) (minimum power=1). X = Dark Side hand cards; Y = Light Side hand cards; A = total number of Dark icons in play; B = total number of Light icons in play; π = 3.141592653589793238462643383...");
        addIcons(Icon.A_NEW_HOPE, Icon.NAV_COMPUTER);
        setSpecies(Species.SINITEEN);
    }

    @Override
    protected List<Modifier> getGameTextAlwaysOnModifiers(final SwccgGame game, PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        final int permCardId = self.getPermanentCardId();
        modifiers.add(new DefinedByGameTextPowerModifier(self,
                new BaseEvaluator() {
                    @Override
                    public float evaluateExpression(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard cardAffected) {
                        PhysicalCard self = gameState.findCardByPermanentId(permCardId);

                        double value = Math.max(1.0, (3 * (SideOrOwner.getCardsInOpponentsHand(gameState, self, true) - SideOrOwner.getCardsInYourHand(gameState, self))) +
                                (2 * SideOrOwner.getOpponentsIconsMoreThanYours(game, self)) + Math.PI);
                        return (float) Math.max(1.0, Math.sqrt(value));
                    }
                }));
        modifiers.add(new DefinedByGameTextDeployCostModifier(self,
                new BaseEvaluator() {
                    @Override
                    public float evaluateExpression(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard cardAffected) {
                        return SideOrOwner.getCardsInYourHand(gameState, gameState.findCardByPermanentId(permCardId));
                    }
                }));
        // More cards in the opponent's hand are better for all of it: power and forfeit
        modifiers.add(new DefinedByGameTextForfeitModifier(self,
                new BaseEvaluator() {
                    @Override
                    public float evaluateExpression(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard cardAffected) {
                        return SideOrOwner.getCardsInOpponentsHand(gameState, gameState.findCardByPermanentId(permCardId), true);
                    }
                }));
        return modifiers;
    }
}
