package com.petcare.service;

import com.petcare.common.BizException;
import com.petcare.dto.PetDtos;
import com.petcare.entity.PetProfile;
import com.petcare.entity.UserAccount;
import com.petcare.repository.PetProfileRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PetService {

    private final PetProfileRepository petProfileRepository;
    private final ViewMapper viewMapper;

    public PetService(PetProfileRepository petProfileRepository, ViewMapper viewMapper) {
        this.petProfileRepository = petProfileRepository;
        this.viewMapper = viewMapper;
    }

    public List<?> listByOwner(Long ownerId) {
        return petProfileRepository.findByOwnerIdOrderByCreatedAtDesc(ownerId).stream().map(viewMapper::toPetView).toList();
    }

    @Transactional
    public Object save(UserAccount owner, PetDtos.SavePetRequest request) {
        PetProfile pet = request.id() == null
                ? new PetProfile()
                : petProfileRepository.findById(request.id()).orElseThrow(() -> new BizException("宠物不存在"));
        if (pet.getId() != null && !pet.getOwner().getId().equals(owner.getId())) {
            throw new BizException("只能修改自己的宠物");
        }
        pet.setOwner(owner);
        pet.setName(request.name());
        pet.setType(request.type());
        pet.setBreed(request.breed());
        pet.setGender(request.gender());
        pet.setBirthday(request.birthday());
        pet.setWeightKg(request.weightKg());
        pet.setNotes(request.notes());
        pet.setAvatarUrl(request.avatarUrl());
        return viewMapper.toPetView(petProfileRepository.save(pet));
    }

    @Transactional
    public void delete(UserAccount owner, Long petId) {
        PetProfile pet = petProfileRepository.findById(petId).orElseThrow(() -> new BizException("宠物不存在"));
        if (!pet.getOwner().getId().equals(owner.getId())) {
            throw new BizException("只能删除自己的宠物");
        }
        petProfileRepository.delete(pet);
    }

    public PetProfile getOwnedPet(UserAccount owner, Long petId) {
        PetProfile pet = petProfileRepository.findById(petId).orElseThrow(() -> new BizException("宠物不存在"));
        if (!pet.getOwner().getId().equals(owner.getId())) {
            throw new BizException("只能操作自己的宠物");
        }
        return pet;
    }
}
