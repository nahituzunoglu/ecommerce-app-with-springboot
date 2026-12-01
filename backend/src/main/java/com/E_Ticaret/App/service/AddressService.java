package com.E_Ticaret.App.service;

import com.E_Ticaret.App.dto.AddressDto;
import com.E_Ticaret.App.dto.AddressDtoIU;
import com.E_Ticaret.App.entity.AddressEntity;
import com.E_Ticaret.App.entity.UserEntity;
import com.E_Ticaret.App.exception.BaseException;
import com.E_Ticaret.App.exception.MessageType;
import com.E_Ticaret.App.mapper.AddressMapper;
import com.E_Ticaret.App.repository.AddressRepository;
import com.E_Ticaret.App.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AddressService {
    private final AddressRepository addressRepository;
    private final UserRepository userRepository;
    private final AddressMapper addressMapper;

    public AddressDto addAddress(String email, AddressDtoIU addressDtoIU){
        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(()-> new BaseException(MessageType.NO_RECORD_EXIST,"Kullanıcı: "+email));

        AddressEntity address = addressMapper.toEntity(addressDtoIU);
        address.setUser(user);

        return addressMapper.toDto(addressRepository.save(address));
    }

    public List<AddressDto> getMyAddresses(String email){
        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(()-> new BaseException(MessageType.NO_RECORD_EXIST,"Kullanıcı: "+email));

        return addressMapper.toDtoList(addressRepository.findByUserId(user.getId()));
    }

    public void deleteAddress(String email,String addressId){
        AddressEntity address = addressRepository.findById(addressId)
                .orElseThrow(()-> new BaseException(MessageType.NO_RECORD_EXIST,"Adres: "+addressId));

        if (!address.getUser().getEmail().equals(email)){
            throw new BaseException(MessageType.FORBIDDEN_ACTION);
        }
        addressRepository.delete(address);
    }
}
