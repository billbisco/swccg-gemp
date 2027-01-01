package com.gempukku.swccgo.cards.set1112.dark;

import com.gempukku.swccgo.cards.AbstractDevice;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.PlayCardZoneOption;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TargetId;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.DeployAsCaptiveOption;
import com.gempukku.swccgo.game.DeploymentRestrictionsOption;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.TriggerConditions;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.effects.LoseForceEffect;
import com.gempukku.swccgo.logic.effects.TargetCardOnTableEffect;
import com.gempukku.swccgo.logic.modifiers.DeployCostToLocationModifier;
import com.gempukku.swccgo.logic.modifiers.EachWeaponDestinyModifier;
import com.gempukku.swccgo.logic.modifiers.ForceGenerationImmuneToLimitModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersQuerying;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.EffectResult;
import com.gempukku.swccgo.logic.timing.TargetingEffect;
import com.gempukku.swccgo.logic.timing.results.MovingResult;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/**
 * Set: Virtual Set 12: Martyrs & Magistrates
 * Type: Device
 * Title: Laser Gate
 */
public class Card1112_036 extends AbstractDevice {
    public Card1112_036() {
        super(Side.DARK, 4, PlayCardZoneOption.BETWEEN_SITES, Title.Laser_Gate, Uniqueness.RESTRICTED_2, ExpansionSet.VIRTUAL_ORIGINAL_SET_12, Rarity.V);
        setVirtualSuffix(true);
        setLore("Security corridors are guarded by a grid of laser emplacements which can be activated upon demand to seal off sensitive areas from intrusion.");
        setGameText("Deploy between two non-exterior Death Star sites. Unless aboard a Lift Tube, for opponent's character to pass opponent must first lose 1 Force. At adjacent sites: weapon destiny draws are -1, your Force generation may not be limited, and opponent's characters are deploy +2.");
        addIcons(Icon.A_NEW_HOPE);
        addKeywords(Keyword.DEPLOYS_ON_SITE);
    }

    private static Filter eligibleSite() {
        return Filters.and(Filters.Death_Star_site, Filters.not(Filters.exterior_site));
    }

    @Override
    protected Filter getValidDeployTargetFilterForCardType(String playerId, final SwccgGame game, final PhysicalCard self, boolean isSimDeployAttached, boolean ignorePresenceOrForceIcons, DeploymentRestrictionsOption deploymentRestrictionsOption, DeployAsCaptiveOption deployAsCaptiveOption) {
        return Filters.location;
    }

    @Override
    protected Filter getGameTextValidDeployTargetFilter(final SwccgGame game, final PhysicalCard self, PlayCardOptionId playCardOptionId, boolean asReact) {
        final Filter eligible = eligibleSite();
        return Filters.and(eligible, new Filter() {
            @Override
            public boolean accepts(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard physicalCard) {
                return Filters.canSpot(game, self, Filters.and(Filters.adjacentSite(physicalCard), eligible));
            }
        });
    }

    @Override
    protected Filter getGameTextValidToUseDeviceFilter(final SwccgGame game, final PhysicalCard self) {
        return eligibleSite();
    }

    @Override
    protected List<TargetingEffect> getGameTextTargetCardsWhenDeployedEffects(final Action action, String playerId, SwccgGame game, final PhysicalCard self, PhysicalCard target, com.gempukku.swccgo.game.PlayCardOption playCardOption) {
        final Filter targetFilter = Filters.and(eligibleSite(), Filters.adjacentSite(target), Filters.not(target));
        TargetingEffect targetingEffect = new TargetCardOnTableEffect(action, playerId, "Choose adjacent Death Star site", targetFilter) {
            @Override
            protected void cardTargeted(int targetGroupId, PhysicalCard chosen) {
                action.addAnimationGroup(chosen);
                self.setTargetedCard(TargetId.EFFECT_TARGET_1, targetGroupId, chosen, targetFilter);
            }
        };
        return Collections.singletonList(targetingEffect);
    }

    /**
     * The two sites this Laser Gate is deployed between (its "adjacent sites").
     */
    private static Filter boundingSites(final PhysicalCard self) {
        final int permCardId = self.getPermanentCardId();
        return new Filter() {
            @Override
            public boolean accepts(GameState gameState, ModifiersQuerying modifiersQuerying, PhysicalCard physicalCard) {
                PhysicalCard gate = gameState.findCardByPermanentId(permCardId);
                if (gate == null || gate.getZone() != Zone.BETWEEN_SITES) {
                    return false;
                }
                PhysicalCard left = gameState.getBetweenSiteLeft(gate);
                PhysicalCard right = gameState.getBetweenSiteRight(gate);
                return (left != null && left.getCardId() == physicalCard.getCardId())
                        || (right != null && right.getCardId() == physicalCard.getCardId());
            }
        };
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        Filter sites = boundingSites(self);
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new EachWeaponDestinyModifier(self, Filters.and(Filters.weapon, Filters.at(sites)), -1));
        modifiers.add(new ForceGenerationImmuneToLimitModifier(self, sites, Filters.any, self.getOwner()));
        modifiers.add(new DeployCostToLocationModifier(self, Filters.and(Filters.opponents(self), Filters.character), 2, sites));
        return modifiers;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, EffectResult effectResult, final PhysicalCard self, int gameTextSourceCardId) {
        if (self.getZone() == Zone.BETWEEN_SITES
                // Only landspeed passes a card between sites (as for the other cards there); other moves go around it
                && TriggerConditions.movingUsingLandspeed(game, effectResult, Filters.any)) {
            MovingResult movingResult = (MovingResult) effectResult;
            PhysicalCard moving = movingResult.getCardMoving();
            PhysicalCard fromLocation = movingResult.getMovingFrom() != null ? game.getModifiersQuerying().getLocationHere(game.getGameState(), movingResult.getMovingFrom()) : null;
            PhysicalCard toLocation = movingResult.getMovingTo() != null ? game.getModifiersQuerying().getLocationHere(game.getGameState(), movingResult.getMovingTo()) : null;
            if (moving == null || fromLocation == null || toLocation == null
                    || !Filters.in(game.getGameState().getBetweenSiteCardsCrossed(fromLocation, toLocation)).accepts(game, self)) {
                return null;
            }

            // Unless aboard a Lift Tube, each of opponent's characters that passes (moving itself, or aboard any
            // other moving vehicle or starship) costs opponent 1 Force.
            Filter opponentsCharacter = Filters.and(Filters.opponents(self), Filters.character);
            int charactersPassing = 0;
            if (opponentsCharacter.accepts(game, moving)) {
                if (!Filters.aboard(Filters.Lift_Tube).accepts(game, moving)) {
                    charactersPassing = 1;
                }
            }
            else if (!Filters.Lift_Tube.accepts(game, moving)) {
                charactersPassing = Filters.countActive(game, self, Filters.and(opponentsCharacter, Filters.aboard(moving)));
            }

            if (charactersPassing > 0) {
                String opponent = game.getOpponent(self.getOwner());
                final RequiredGameTextTriggerAction action = new RequiredGameTextTriggerAction(self, gameTextSourceCardId);
                action.setText("Lose " + charactersPassing + " Force to pass");
                action.setActionMsg("Make " + opponent + " lose " + charactersPassing + " Force to pass " + GameUtils.getCardLink(self) + " with " + GameUtils.getCardLink(moving));
                action.appendEffect(new LoseForceEffect(action, opponent, charactersPassing));
                return Collections.singletonList(action);
            }
        }
        return null;
    }
}
