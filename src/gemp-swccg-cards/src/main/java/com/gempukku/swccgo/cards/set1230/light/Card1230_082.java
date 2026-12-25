package com.gempukku.swccgo.cards.set1230.light;

import com.gempukku.swccgo.cards.AbstractAlien;
import com.gempukku.swccgo.cards.conditions.AtCondition;
import com.gempukku.swccgo.cards.conditions.GameTextModificationCondition;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.conditions.AndCondition;
import com.gempukku.swccgo.logic.conditions.Condition;
import com.gempukku.swccgo.logic.conditions.NotCondition;
import com.gempukku.swccgo.logic.modifiers.ForceDrainBonusesMayNotBeCanceledModifier;
import com.gempukku.swccgo.logic.modifiers.ForceDrainsMayNotBeCanceledModifier;
import com.gempukku.swccgo.logic.modifiers.ImmuneToAttritionLessThanModifier;
import com.gempukku.swccgo.logic.modifiers.Modifier;
import com.gempukku.swccgo.logic.modifiers.ModifyGameTextType;

import java.util.LinkedList;
import java.util.List;

/**
 * Set: Virtual Block 3
 * Type: Character
 * Subtype: Alien
 * Title: Tawss Khaa
 */
public class Card1230_082 extends AbstractAlien {
    public Card1230_082() {
        this(ExpansionSet.VIRTUAL_BLOCK_3);
    }

    /** For the Original Virtual printing, which prints the same text. */
    protected Card1230_082(ExpansionSet expansionSet) {
        super(Side.LIGHT, 2, 3, 3, 4, 4, Title.Tawss_Khaa, Uniqueness.UNIQUE, expansionSet, Rarity.V);
        setVirtualSuffix(true);
        setLore("Female Nimbanel fortune teller. Roams the wastes of Tatooine. Trained in the ways of a Sakiyan hunter. Now tracks them for the Alliance. Risk-taker.");
        setGameText("While at a battleground planet site, your Force drains and Force drain bonuses here and at same site as Sergeant Doallyn may not be canceled. Immune to attrition < 3.");
        setSpecies(Species.NIMBANEL);
        addIcons(Icon.SPECIAL_EDITION);
        addKeywords(Keyword.FEMALE);
    }

    @Override
    protected List<Modifier> getGameTextWhileActiveInPlayModifiers(SwccgGame game, final PhysicalCard self) {
        String playerId = self.getOwner();
        Condition atBattlegroundPlanetSite = new AtCondition(self, Filters.and(Filters.battleground, Filters.planet_site));
        Filter locations = Filters.or(Filters.here(self), Filters.sameSiteAs(self, Filters.Doallyn));
        Condition affectsOnlyThisSite = new GameTextModificationCondition(self, ModifyGameTextType.LEGACY__TAWSS_KHAA_V__AFFECTS_FORCE_DRAINS_ONLY_AT_HER_SITE);
        Condition bothSites = new AndCondition(atBattlegroundPlanetSite, new NotCondition(affectsOnlyThisSite));
        Condition onlyThisSite = new AndCondition(atBattlegroundPlanetSite, affectsOnlyThisSite);

        List<Modifier> modifiers = new LinkedList<Modifier>();
        modifiers.add(new ForceDrainsMayNotBeCanceledModifier(self, locations, bothSites, null, playerId));
        modifiers.add(new ForceDrainsMayNotBeCanceledModifier(self, Filters.here(self), onlyThisSite, null, playerId));
        modifiers.add(new ForceDrainBonusesMayNotBeCanceledModifier(self, bothSites, Filters.or(Filters.your(self), Filters.location), locations));
        modifiers.add(new ForceDrainBonusesMayNotBeCanceledModifier(self, onlyThisSite, Filters.or(Filters.your(self), Filters.location), Filters.here(self)));
        modifiers.add(new ImmuneToAttritionLessThanModifier(self, 3));
        return modifiers;
    }
}
