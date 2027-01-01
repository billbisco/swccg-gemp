package com.gempukku.swccgo.cards.set1106.dark;

import com.gempukku.swccgo.cards.AbstractNormalEffect;
import com.gempukku.swccgo.cards.actions.WeatherVaneActionBuilder;
import com.gempukku.swccgo.cards.conditions.OnTableCondition;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.PlayCardZoneOption;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.actions.RequiredGameTextTriggerAction;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.TotalForceGenerationModifier;
import com.gempukku.swccgo.logic.timing.EffectResult;

import java.util.LinkedList;
import java.util.List;

/**
 * Set: Virtual Set 6: City In The Clouds
 * Type: Effect
 * Title: Weather Vane
 */
public class Card1106_049 extends AbstractNormalEffect {
    public Card1106_049() {
        super(Side.DARK, 4, PlayCardZoneOption.YOUR_SIDE_OF_TABLE, Title.Weather_Vane, Uniqueness.UNIQUE, ExpansionSet.VIRTUAL_ORIGINAL_SET_6, Rarity.V);
        setVirtualSuffix(true);
        setLore("Not a good place to hang around.");
        setGameText("Deploy on table. Character here lost if new character arrives. Your Force generation is +2 while Bespin: Cloud City on table. During owner's control phase, they must relocate character here to a Cloud City site (if a bounty hunter on Cloud City, character captured instead). (Immune to Alter.)");
        addIcons(Icon.CLOUD_CITY);
        addImmuneToCardTitle(Title.Alter);
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new TotalForceGenerationModifier(self, new OnTableCondition(self, Filters.Bespin_Cloud_City), 2, self.getOwner()));
        return modifiers;
    }

    @Override
    protected List<RequiredGameTextTriggerAction> getGameTextRequiredAfterTriggers(SwccgGame game, EffectResult effectResult, PhysicalCard self, int gameTextSourceCardId) {
        List<RequiredGameTextTriggerAction> actions = WeatherVaneActionBuilder.loseEarlierCharacter(game, effectResult, self, gameTextSourceCardId);
        PhysicalCard character = WeatherVaneActionBuilder.characterToRelocate(game, effectResult, self, Phase.CONTROL);
        if (character == null)
            return actions;

        actions = WeatherVaneActionBuilder.capture(game, character, self, gameTextSourceCardId);
        if (actions == null)
            actions = WeatherVaneActionBuilder.relocate(game, character, self, gameTextSourceCardId, Filters.Cloud_City_site, "a Cloud City site");
        return actions;
    }
}
